package com.bookmyshow.booking.service;

import com.bookmyshow.booking.client.SeatsServiceClient;
import com.bookmyshow.booking.client.ShowsServiceClient;
import com.bookmyshow.booking.client.UserServiceClient;
import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.SeatClientDto;
import com.bookmyshow.booking.dto.request.CreateBookingRequest;
import com.bookmyshow.booking.dto.response.BookingResponse;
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
import com.bookmyshow.booking.service.impl.BookingServiceImpl;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingMapper bookingMapper;
    @Mock
    private UserServiceClient userServiceClient;
    @Mock
    private ShowsServiceClient showsServiceClient;
    @Mock
    private SeatsServiceClient seatsServiceClient;

    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(bookingRepository, paymentRepository, bookingMapper,
                userServiceClient, showsServiceClient, seatsServiceClient);
    }

    private SeatClientDto seat(long id, long showId, String label, String price) {
        SeatClientDto dto = new SeatClientDto();
        dto.setId(id);
        dto.setShowId(showId);
        dto.setSeatLabel(label);
        dto.setPrice(new BigDecimal(price));
        dto.setStatus("AVAILABLE");
        return dto;
    }

    private ExternalApiResponse<SeatClientDto> envelope(SeatClientDto seat) {
        ExternalApiResponse<SeatClientDto> response = new ExternalApiResponse<>();
        response.setSuccess(true);
        response.setData(seat);
        return response;
    }

    private CreateBookingRequest request(Long userId, Long showId, List<Long> seatIds, String idempotencyKey) {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(userId);
        request.setShowId(showId);
        request.setSeatIds(seatIds);
        request.setIdempotencyKey(idempotencyKey);
        return request;
    }

    @Test
    void create_shouldConfirmBooking_andConfirmSeats_whenPaymentSucceeds() {
        ReflectionTestUtils.setField(bookingService, "paymentFailureRate", 0.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatsServiceClient.getSeatById(10L)).thenReturn(envelope(seat(10L, 1L, "A1", "200.00")));
        when(seatsServiceClient.getSeatById(11L)).thenReturn(envelope(seat(11L, 1L, "A2", "200.00")));
        when(bookingMapper.toResponse(any(Booking.class), any(Payment.class)))
                .thenAnswer(inv -> BookingResponse.builder()
                        .status(((Booking) inv.getArgument(0)).getStatus())
                        .paymentStatus(((Payment) inv.getArgument(1)).getStatus())
                        .build());

        CreateBookingRequest request = request(1L, 1L, List.of(10L, 11L), null);
        BookingResponse response = bookingService.create(request);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.SUCCESS);
        verify(seatsServiceClient).holdSeat(10L);
        verify(seatsServiceClient).holdSeat(11L);
        verify(seatsServiceClient).confirmSeat(10L);
        verify(seatsServiceClient).confirmSeat(11L);
        verify(seatsServiceClient, never()).releaseSeat(anyLong());
    }

    @Test
    void create_shouldFailBooking_andReleaseSeats_whenPaymentFails() {
        ReflectionTestUtils.setField(bookingService, "paymentFailureRate", 1.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(2L);
            return b;
        });
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatsServiceClient.getSeatById(20L)).thenReturn(envelope(seat(20L, 1L, "B1", "150.00")));
        when(bookingMapper.toResponse(any(Booking.class), any(Payment.class)))
                .thenAnswer(inv -> BookingResponse.builder()
                        .status(((Booking) inv.getArgument(0)).getStatus())
                        .paymentStatus(((Payment) inv.getArgument(1)).getStatus())
                        .build());

        CreateBookingRequest request = request(1L, 1L, List.of(20L), null);
        BookingResponse response = bookingService.create(request);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.FAILED);
        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);
        verify(seatsServiceClient).holdSeat(20L);
        verify(seatsServiceClient).releaseSeat(20L);
        verify(seatsServiceClient, never()).confirmSeat(anyLong());
    }

    @Test
    void create_shouldReturnExistingBooking_whenIdempotencyKeyAlreadyResolved() {
        Booking existing = Booking.builder().id(9L).status(BookingStatus.CONFIRMED)
                .idempotencyKey("key-123").seats(Collections.emptyList()).build();
        when(bookingRepository.findByIdempotencyKey("key-123")).thenReturn(Optional.of(existing));
        when(paymentRepository.findByBookingId(9L)).thenReturn(Optional.empty());
        when(bookingMapper.toResponse(existing, null))
                .thenReturn(BookingResponse.builder().id(9L).status(BookingStatus.CONFIRMED).build());

        CreateBookingRequest request = request(1L, 1L, List.of(10L), "key-123");
        BookingResponse response = bookingService.create(request);

        assertThat(response.getId()).isEqualTo(9L);
        verifyNoInteractions(userServiceClient, showsServiceClient, seatsServiceClient);
    }

    @Test
    void create_shouldThrowNotFound_whenUserMissing() {
        Request feignRequest = Request.create(Request.HttpMethod.GET, "/api/v1/users/1",
                Collections.emptyMap(), null, new RequestTemplate());
        when(userServiceClient.getUserById(1L)).thenThrow(new FeignException.NotFound("not found", feignRequest, null, null));

        CreateBookingRequest request = request(1L, 1L, List.of(10L), null);

        assertThatThrownBy(() -> bookingService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User");

        verifyNoInteractions(showsServiceClient, seatsServiceClient);
    }

    @Test
    void create_shouldThrow_whenSeatDoesNotBelongToRequestedShow() {
        when(seatsServiceClient.getSeatById(10L)).thenReturn(envelope(seat(10L, 99L, "A1", "200.00")));

        CreateBookingRequest request = request(1L, 1L, List.of(10L), null);

        assertThatThrownBy(() -> bookingService.create(request))
                .isInstanceOf(SeatUnavailableException.class)
                .hasMessageContaining("does not belong");

        verify(seatsServiceClient, never()).holdSeat(anyLong());
    }

    @Test
    void create_shouldRollBackEarlierHolds_whenALaterSeatHoldConflicts() {
        when(seatsServiceClient.getSeatById(10L)).thenReturn(envelope(seat(10L, 1L, "A1", "200.00")));
        when(seatsServiceClient.getSeatById(11L)).thenReturn(envelope(seat(11L, 1L, "A2", "200.00")));
        Request feignRequest = Request.create(Request.HttpMethod.POST, "/api/v1/seats/11/hold",
                Collections.emptyMap(), null, new RequestTemplate());
        when(seatsServiceClient.holdSeat(11L)).thenThrow(new FeignException.Conflict("conflict", feignRequest, null, null));

        CreateBookingRequest request = request(1L, 1L, List.of(10L, 11L), null);

        assertThatThrownBy(() -> bookingService.create(request))
                .isInstanceOf(SeatUnavailableException.class);

        verify(seatsServiceClient).holdSeat(10L);
        verify(seatsServiceClient).releaseSeat(10L);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void getById_shouldThrowNotFound_whenBookingMissing() {
        when(bookingRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
