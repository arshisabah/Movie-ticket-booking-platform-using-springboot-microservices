package com.bookmyshow.shows.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Subset of movies-service's {@code MovieResponse}. Only the fields
 * shows-service actually needs are declared; unknown fields are ignored so
 * this doesn't break if movies-service adds new fields later.
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MovieClientDto {
    private Long id;
    private String title;
    private Integer duration;
}
