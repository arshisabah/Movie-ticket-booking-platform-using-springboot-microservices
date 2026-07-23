package com.bookmyshow.booking.service.impl;

import com.bookmyshow.booking.client.SeatsServiceClient;
import com.bookmyshow.booking.client.ShowsServiceClient;
import com.bookmyshow.booking.client.UserServiceClient;
import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.SeatClientDto;
import com.bookmyshow.booking.dto.request.CreateBookingRequest;
import com.bookmyshow.booking.dto.response.BookingResponse;
import com.bookmyshow.booking.dto.response.PageResponse;
import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.BookingSeat;
import com.bookmyshow.booking.entity.BookingStatus;
import com.bookmyshow.booking.entity.Payment;
import com.bookmyshow.booking.entity.PaymentStatus;
import com.bookmyshow.booking.exception.ResourceNotFoundException;
import com.bookmyshow.booking.exception.SeatUnavailableException;
import com.bookmyshow.booking.mapper.BookingMapper;
import com.bookmyshow.booking.repository.BookingRepository;
import com.bookmyshow.booking.repository.PaymentRepository;
import com.bookmyshow.booking.service.BookingService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final BookingMapper bookingMapper;
    private final UserServiceClient userServiceClient;
    private final ShowsServiceClient showsServiceClient;
    private final SeatsServiceClient seatsServiceClient;
    private final Random random = new Random();

    @Value("${booking.payment-failure-rate:0.1}")
    private double paymentFailureRate;

    @Override
    @Transactional
    public BookingResponse create(CreateBookingRequest request) {
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<Booking> existing = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                log.info("Idempotency key {} already resolved to booking id={}; returning existing booking",
                        request.getIdempotencyKey(), existing.get().getId());
                return toResponse(existing.get());
            }
        }

        fetchUser(request.getUserId());
        fetchShow(request.getShowId());

        List<Long> seatIds = request.getSeatIds();
        List<SeatClientDto> seatDetails = new ArrayList<>();
        for (Long seatId : seatIds) {
            SeatClientDto seat = fetchSeat(seatId);
            if (!seat.getShowId().equals(request.getShowId())) {
                throw new SeatUnavailableException(
                        "Seat id " + seatId + " does not belong to show id " + request.getShowId());
            }
            seatDetails.add(seat);
        }

        holdAllOrNothing(seatIds);

        BigDecimal totalAmount = seatDetails.stream()
                .map(SeatClientDto::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Booking booking = Booking.builder()
                .userId(request.getUserId())
                .showId(request.getShowId())
                .status(BookingStatus.INITIATED)
                .totalAmount(totalAmount)
                .idempotencyKey(blankToNull(request.getIdempotencyKey()))
                .createdAt(LocalDateTime.now())
                .build();
        for (SeatClientDto seat : seatDetails) {
            booking.addSeat(BookingSeat.builder()
                    .seatId(seat.getId())
                    .seatLabel(seat.getSeatLabel())
                    .price(seat.getPrice())
                    .build());
        }
        booking = bookingRepository.save(booking);

        Payment payment = processPayment(booking, seatIds);

        log.info("Booking id={} for userId={} showId={} resolved to status={} (payment={})",
                booking.getId(), booking.getUserId(), booking.getShowId(), booking.getStatus(), payment.getStatus());

        return bookingMapper.toResponse(booking, payment);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> search(Long userId, Long showId, BookingStatus status, Pageable pageable) {
        Page<BookingResponse> page = bookingRepository.search(userId, showId, status, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    /**
     * Simulates a payment attempt against the booking's total amount. On
     * success, confirms every held seat as BOOKED and marks the booking
     * CONFIRMED. On failure, releases every held seat back to AVAILABLE and
     * marks the booking FAILED. Either way a Payment row is recorded.
     */
    private Payment processPayment(Booking booking, List<Long> seatIds) {
        boolean success = random.nextDouble() >= paymentFailureRate;
        String transactionRef = "TXN-" + UUID.randomUUID();

        if (success) {
            for (Long seatId : seatIds) {
                seatsServiceClient.confirmSeat(seatId);
            }
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setConfirmedAt(LocalDateTime.now());
        } else {
            releaseSeatsQuietly(seatIds);
            booking.setStatus(BookingStatus.FAILED);
        }
        bookingRepository.save(booking);

        Payment payment = Payment.builder()
                .bookingId(booking.getId())
                .amount(booking.getTotalAmount())
                .status(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                .transactionRef(transactionRef)
                .paidAt(LocalDateTime.now())
                .build();
        return paymentRepository.save(payment);
    }

    /** Holds every seat in order; if any hold fails, releases whatever was already held and raises the same conflict to the caller. */
    private void holdAllOrNothing(List<Long> seatIds) {
        List<Long> held = new ArrayList<>();
        for (Long seatId : seatIds) {
            try {
                seatsServiceClient.holdSeat(seatId);
                held.add(seatId);
            } catch (FeignException.Conflict ex) {
                releaseSeatsQuietly(held);
                throw new SeatUnavailableException("Seat id " + seatId + " is no longer available to hold");
            } catch (FeignException.NotFound ex) {
                releaseSeatsQuietly(held);
                throw new ResourceNotFoundException("Seat not found with id: " + seatId);
            }
        }
    }

    /** Best-effort release used for rollback paths; a failure here is logged, not propagated, since the caller is already handling a different error. */
    private void releaseSeatsQuietly(List<Long> seatIds) {
        for (Long seatId : seatIds) {
            try {
                seatsServiceClient.releaseSeat(seatId);
            } catch (FeignException ex) {
                log.warn("Failed to release seat id={} during rollback: {}", seatId, ex.getMessage());
            }
        }
    }

    private void fetchUser(Long userId) {
        try {
            userServiceClient.getUserById(userId);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
    }

    private void fetchShow(Long showId) {
        try {
            showsServiceClient.getShowById(showId);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Show not found with id: " + showId);
        }
    }

    private SeatClientDto fetchSeat(Long seatId) {
        try {
            ExternalApiResponse<SeatClientDto> response = seatsServiceClient.getSeatById(seatId);
            return response.getData();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Seat not found with id: " + seatId);
        }
    }

    private BookingResponse toResponse(Booking booking) {
        Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
        return bookingMapper.toResponse(booking, payment);
    }

    private Booking findOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
