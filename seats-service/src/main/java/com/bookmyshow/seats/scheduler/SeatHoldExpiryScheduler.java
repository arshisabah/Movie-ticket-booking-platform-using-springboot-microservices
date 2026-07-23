package com.bookmyshow.seats.scheduler;

import com.bookmyshow.seats.service.SeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically releases seats stuck in LOCKED because the booking that held
 * them was abandoned (browser closed, payment never completed, etc.) instead
 * of confirming or explicitly releasing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatHoldExpiryScheduler {

    private final SeatService seatService;

    @Scheduled(fixedRateString = "${seats.hold-expiry-check-interval-ms:60000}")
    public void releaseExpiredHolds() {
        int released = seatService.releaseExpiredHolds();
        if (released > 0) {
            log.info("Hold-expiry sweep released {} seat(s)", released);
        }
    }
}
