package com.bookmyshow.booking.exception;

/** Thrown when one or more requested seats can't be held — already taken, or don't belong to the requested show. */
public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
