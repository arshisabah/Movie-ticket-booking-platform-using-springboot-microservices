package com.bookmyshow.seats.service.impl;

import com.bookmyshow.seats.client.ScreensServiceClient;
import com.bookmyshow.seats.client.ShowsServiceClient;
import com.bookmyshow.seats.client.dto.ExternalApiResponse;
import com.bookmyshow.seats.client.dto.ScreenClientDto;
import com.bookmyshow.seats.client.dto.ShowClientDto;
import com.bookmyshow.seats.dto.request.GenerateSeatsRequest;
import com.bookmyshow.seats.dto.response.PageResponse;
import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.Seat;
import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import com.bookmyshow.seats.exception.ResourceNotFoundException;
import com.bookmyshow.seats.exception.SeatUnavailableException;
import com.bookmyshow.seats.exception.SeatsAlreadyGeneratedException;
import com.bookmyshow.seats.mapper.SeatMapper;
import com.bookmyshow.seats.repository.SeatRepository;
import com.bookmyshow.seats.service.SeatService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private static final BigDecimal STANDARD_MULTIPLIER = new BigDecimal("1.0");
    private static final BigDecimal PREMIUM_MULTIPLIER = new BigDecimal("1.4");
    private static final BigDecimal RECLINER_MULTIPLIER = new BigDecimal("1.8");

    private final SeatRepository seatRepository;
    private final SeatMapper seatMapper;
    private final ShowsServiceClient showsServiceClient;
    private final ScreensServiceClient screensServiceClient;

    @Value("${seats.seats-per-row:10}")
    private int seatsPerRow;

    @Value("${seats.hold-expiry-minutes:5}")
    private int holdExpiryMinutes;

    @Override
    @Transactional
    public List<SeatResponse> generate(GenerateSeatsRequest request) {
        Long showId = request.getShowId();
        if (seatRepository.existsByShowId(showId)) {
            throw new SeatsAlreadyGeneratedException("Seats have already been generated for show id: " + showId);
        }

        ShowClientDto show = fetchShow(showId);
        ScreenClientDto screen = fetchScreen(show.getScreenId());

        int totalSeats = screen.getTotalSeats();
        int totalRows = (int) Math.ceil((double) totalSeats / seatsPerRow);

        List<Seat> seats = new ArrayList<>();
        int remaining = totalSeats;
        for (int rowIndex = 0; rowIndex < totalRows; rowIndex++) {
            String rowLabel = rowLabelFor(rowIndex);
            int seatsInRow = Math.min(seatsPerRow, remaining);
            SeatCategory category = categoryFor(rowIndex, totalRows);
            BigDecimal price = priceFor(show.getBasePrice(), category);

            for (int seatNumber = 1; seatNumber <= seatsInRow; seatNumber++) {
                seats.add(Seat.builder()
                        .showId(showId)
                        .rowLabel(rowLabel)
                        .seatNumber(seatNumber)
                        .seatLabel(rowLabel + seatNumber)
                        .category(category)
                        .price(price)
                        .status(SeatStatus.AVAILABLE)
                        .build());
            }
            remaining -= seatsInRow;
        }

        List<Seat> saved = seatRepository.saveAll(seats);
        log.info("Generated {} seats for show id={} across {} rows", saved.size(), showId, totalRows);
        return saved.stream().map(seatMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SeatResponse getById(Long id) {
        return seatMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SeatResponse> search(Long showId, SeatStatus status, SeatCategory category, Pageable pageable) {
        Page<SeatResponse> page = seatRepository.search(showId, status, category, pageable)
                .map(seatMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public SeatResponse hold(Long id) {
        Seat seat = findOrThrow(id);
        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new SeatUnavailableException(
                    "Seat " + seat.getSeatLabel() + " is not available to hold (current status: " + seat.getStatus() + ")");
        }
        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockedAt(LocalDateTime.now());
        Seat saved = seatRepository.save(seat);
        log.info("Held seat id={} label={} for show id={}", saved.getId(), saved.getSeatLabel(), saved.getShowId());
        return seatMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SeatResponse release(Long id) {
        Seat seat = findOrThrow(id);
        if (seat.getStatus() != SeatStatus.LOCKED) {
            throw new SeatUnavailableException(
                    "Seat " + seat.getSeatLabel() + " is not held, so it cannot be released (current status: " + seat.getStatus() + ")");
        }
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setLockedAt(null);
        Seat saved = seatRepository.save(seat);
        log.info("Released seat id={} label={} for show id={}", saved.getId(), saved.getSeatLabel(), saved.getShowId());
        return seatMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SeatResponse confirm(Long id) {
        Seat seat = findOrThrow(id);
        if (seat.getStatus() != SeatStatus.LOCKED) {
            throw new SeatUnavailableException(
                    "Seat " + seat.getSeatLabel() + " must be held before it can be confirmed (current status: " + seat.getStatus() + ")");
        }
        seat.setStatus(SeatStatus.BOOKED);
        seat.setLockedAt(null);
        Seat saved = seatRepository.save(seat);
        log.info("Confirmed seat id={} label={} for show id={}", saved.getId(), saved.getSeatLabel(), saved.getShowId());
        return seatMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public int releaseExpiredHolds() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(holdExpiryMinutes);
        List<Seat> expired = seatRepository.findByStatusAndLockedAtBefore(SeatStatus.LOCKED, cutoff);
        expired.forEach(seat -> {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setLockedAt(null);
        });
        seatRepository.saveAll(expired);
        if (!expired.isEmpty()) {
            log.info("Released {} expired seat holds (older than {} minutes)", expired.size(), holdExpiryMinutes);
        }
        return expired.size();
    }

    /**
     * Front rows are cheapest, back rows are priciest: first 30% of rows are
     * STANDARD, the next 45% are PREMIUM, and the back 25% are RECLINER.
     */
    private SeatCategory categoryFor(int rowIndex, int totalRows) {
        double fraction = totalRows == 1 ? 0 : (double) rowIndex / (totalRows - 1);
        if (fraction < 0.30) {
            return SeatCategory.STANDARD;
        } else if (fraction < 0.75) {
            return SeatCategory.PREMIUM;
        } else {
            return SeatCategory.RECLINER;
        }
    }

    private BigDecimal priceFor(BigDecimal basePrice, SeatCategory category) {
        BigDecimal multiplier = switch (category) {
            case STANDARD -> STANDARD_MULTIPLIER;
            case PREMIUM -> PREMIUM_MULTIPLIER;
            case RECLINER -> RECLINER_MULTIPLIER;
        };
        return basePrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    /** 0 -> "A", 25 -> "Z", 26 -> "AA", following spreadsheet-style column naming. */
    private String rowLabelFor(int rowIndex) {
        StringBuilder label = new StringBuilder();
        int n = rowIndex;
        do {
            label.insert(0, (char) ('A' + (n % 26)));
            n = n / 26 - 1;
        } while (n >= 0);
        return label.toString();
    }

    private ShowClientDto fetchShow(Long showId) {
        try {
            ExternalApiResponse<ShowClientDto> response = showsServiceClient.getShowById(showId);
            return response.getData();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Show not found with id: " + showId);
        }
    }

    private ScreenClientDto fetchScreen(Long screenId) {
        try {
            ExternalApiResponse<ScreenClientDto> response = screensServiceClient.getScreenById(screenId);
            return response.getData();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Screen not found with id: " + screenId);
        }
    }

    private Seat findOrThrow(Long id) {
        return seatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + id));
    }
}
