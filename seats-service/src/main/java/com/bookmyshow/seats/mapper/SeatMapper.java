package com.bookmyshow.seats.mapper;

import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.Seat;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SeatMapper {

    SeatResponse toResponse(Seat seat);
}
