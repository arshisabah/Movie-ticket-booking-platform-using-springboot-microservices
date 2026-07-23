package com.bookmyshow.shows.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Reschedules or reprices an existing show. movieId/screenId are
 * intentionally not editable here — to change either, delete and recreate
 * the show so overlap validation runs against the correct screen again.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateShowRequest {

    @NotNull(message = "Show time is required")
    @Future(message = "Show time must be in the future")
    private LocalDateTime showTime;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than zero")
    private BigDecimal basePrice;
}
