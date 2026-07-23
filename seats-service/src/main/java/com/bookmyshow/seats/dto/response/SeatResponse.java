package com.bookmyshow.seats.dto.response;

import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatResponse {
    private Long id;
    private Long showId;
    private String seatLabel;
    private String rowLabel;
    private Integer seatNumber;
    private SeatCategory category;
    private BigDecimal price;
    private SeatStatus status;
}
