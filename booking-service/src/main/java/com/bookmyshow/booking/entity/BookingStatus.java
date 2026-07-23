package com.bookmyshow.booking.entity;

/**
 * INITIATED is set the instant a booking row is persisted (seats have been
 * validated and are being held) and is always resolved, within the same
 * request, to either CONFIRMED (payment succeeded, seats confirmed as
 * BOOKED) or FAILED (payment declined, or seats could not all be held;
 * seats-service holds are released back to AVAILABLE).
 */
public enum BookingStatus {
    INITIATED, CONFIRMED, FAILED
}
