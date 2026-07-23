package com.bookmyshow.seats.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Subset of shows-service's {@code ShowResponse}. Only the fields
 * seats-service actually needs are declared; unknown fields are ignored so
 * this doesn't break if shows-service adds new fields later.
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShowClientDto {
    private Long id;
    private Long screenId;
    private BigDecimal basePrice;
}
