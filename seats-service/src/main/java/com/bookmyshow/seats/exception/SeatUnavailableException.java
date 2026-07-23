package com.bookmyshow.seats.exception;

/**
 * Thrown when a seat isn't in the state a transition requires — e.g. holding
 * a seat that isn't AVAILABLE, or confirming/releasing one that isn't LOCKED.
 */
public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
