package com.bookmyshow.booking.mapper;

import com.bookmyshow.booking.dto.response.BookingSeatResponse;
import com.bookmyshow.booking.entity.BookingSeat;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:21:55+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class BookingMapperImpl implements BookingMapper {

    @Override
    public BookingSeatResponse toSeatResponse(BookingSeat seat) {
        if ( seat == null ) {
            return null;
        }

        BookingSeatResponse.BookingSeatResponseBuilder bookingSeatResponse = BookingSeatResponse.builder();

        bookingSeatResponse.price( seat.getPrice() );
        bookingSeatResponse.seatId( seat.getSeatId() );
        bookingSeatResponse.seatLabel( seat.getSeatLabel() );

        return bookingSeatResponse.build();
    }

    @Override
    public List<BookingSeatResponse> toSeatResponses(List<BookingSeat> seats) {
        if ( seats == null ) {
            return null;
        }

        List<BookingSeatResponse> list = new ArrayList<BookingSeatResponse>( seats.size() );
        for ( BookingSeat bookingSeat : seats ) {
            list.add( toSeatResponse( bookingSeat ) );
        }

        return list;
    }
}
