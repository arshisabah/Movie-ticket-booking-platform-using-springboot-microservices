package com.bookmyshow.booking.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Subset of shows-service's {@code ShowResponse}. Unknown fields are ignored. */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShowClientDto {
    private Long id;
    private Long screenId;
    private Long movieId;
}
