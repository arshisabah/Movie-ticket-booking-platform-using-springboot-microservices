package com.bookmyshow.seats.exception;

public class SeatsAlreadyGeneratedException extends RuntimeException {
    public SeatsAlreadyGeneratedException(String message) {
        super(message);
    }
}
