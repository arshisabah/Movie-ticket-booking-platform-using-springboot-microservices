package com.bookmyshow.movies.dto.request;

import com.bookmyshow.movies.entity.Certificate;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMovieRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language must not exceed 50 characters")
    private String language;

    @NotBlank(message = "Genre is required")
    @Size(max = 50, message = "Genre must not exceed 50 characters")
    private String genre;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be a positive number of minutes")
    @Max(value = 600, message = "Duration seems unrealistic (max 600 minutes)")
    private Integer duration;

    @NotNull(message = "Certificate is required")
    private Certificate certificate;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Size(max = 500, message = "Poster URL must not exceed 500 characters")
    private String posterUrl;
}
