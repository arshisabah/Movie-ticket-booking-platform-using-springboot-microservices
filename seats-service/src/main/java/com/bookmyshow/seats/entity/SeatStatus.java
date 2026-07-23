package com.bookmyshow.seats.entity;

/**
 * AVAILABLE -&gt; LOCKED (held while a booking is in progress) -&gt; BOOKED
 * (confirmed) or back to AVAILABLE (released, either explicitly or by the
 * hold-expiry scheduler).
 */
public enum SeatStatus {
    AVAILABLE, LOCKED, BOOKED
}
