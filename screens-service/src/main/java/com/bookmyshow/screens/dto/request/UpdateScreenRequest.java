package com.bookmyshow.screens.dto.request;

import com.bookmyshow.screens.entity.ScreenType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateScreenRequest {

    @NotBlank(message = "Screen name is required")
    @Size(max = 100, message = "Screen name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Theatre name is required")
    @Size(max = 200, message = "Theatre name must not exceed 200 characters")
    private String theatreName;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Total seats must be a positive number")
    @Max(value = 2000, message = "Total seats seems unrealistic (max 2000)")
    private Integer totalSeats;

    @NotNull(message = "Screen type is required")
    private ScreenType screenType;
}
