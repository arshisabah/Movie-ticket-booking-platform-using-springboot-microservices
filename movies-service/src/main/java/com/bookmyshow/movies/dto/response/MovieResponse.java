package com.bookmyshow.movies.dto.response;

import com.bookmyshow.movies.entity.Certificate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieResponse {
    private Long id;
    private String title;
    private String language;
    private String genre;
    private Integer duration;
    private Certificate certificate;
    private LocalDate releaseDate;
    private String description;
    private String posterUrl;
}
