package com.bookmyshow.booking.client.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Mirrors the {@code ApiResponse<T>} envelope every service in this platform
 * returns, so Feign can deserialize downstream responses without depending
 * on another service's internal DTO classes.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExternalApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private List<String> errors;
    private String timestamp;
}
