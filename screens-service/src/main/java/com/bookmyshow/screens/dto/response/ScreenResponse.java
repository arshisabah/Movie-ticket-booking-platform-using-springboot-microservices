package com.bookmyshow.screens.dto.response;

import com.bookmyshow.screens.entity.ScreenType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreenResponse {
    private Long id;
    private String name;
    private String theatreName;
    private String city;
    private Integer totalSeats;
    private ScreenType screenType;
}
