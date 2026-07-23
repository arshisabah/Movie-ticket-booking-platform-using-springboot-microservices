package com.bookmyshow.shows.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Subset of screens-service's {@code ScreenResponse}. Only the fields
 * shows-service actually needs are declared; unknown fields are ignored so
 * this doesn't break if screens-service adds new fields later.
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScreenClientDto {
    private Long id;
    private String name;
    private String theatreName;
    private String city;
    private Integer totalSeats;
}
