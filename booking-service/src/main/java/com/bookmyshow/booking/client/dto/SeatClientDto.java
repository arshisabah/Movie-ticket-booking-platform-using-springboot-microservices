package com.bookmyshow.booking.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Subset of seats-service's {@code SeatResponse}. Unknown fields are ignored. */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SeatClientDto {
    private Long id;
    private Long showId;
    private String seatLabel;
    private BigDecimal price;
    private String status;
}
