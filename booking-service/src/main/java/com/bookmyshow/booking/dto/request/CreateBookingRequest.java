package com.bookmyshow.booking.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotNull(message = "Show id is required")
    private Long showId;

    @NotEmpty(message = "At least one seat id is required")
    private List<Long> seatIds;

    /** Optional: a retried request with the same key returns the original booking instead of creating a new one. */
    private String idempotencyKey;
}
