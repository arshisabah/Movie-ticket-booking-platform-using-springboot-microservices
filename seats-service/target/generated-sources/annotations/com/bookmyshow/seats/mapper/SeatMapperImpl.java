package com.bookmyshow.seats.mapper;

import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.Seat;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:22:06+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class SeatMapperImpl implements SeatMapper {

    @Override
    public SeatResponse toResponse(Seat seat) {
        if ( seat == null ) {
            return null;
        }

        SeatResponse.SeatResponseBuilder seatResponse = SeatResponse.builder();

        seatResponse.category( seat.getCategory() );
        seatResponse.id( seat.getId() );
        seatResponse.price( seat.getPrice() );
        seatResponse.rowLabel( seat.getRowLabel() );
        seatResponse.seatLabel( seat.getSeatLabel() );
        seatResponse.seatNumber( seat.getSeatNumber() );
        seatResponse.showId( seat.getShowId() );
        seatResponse.status( seat.getStatus() );

        return seatResponse.build();
    }
}
