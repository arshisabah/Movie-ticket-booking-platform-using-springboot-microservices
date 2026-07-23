package com.bookmyshow.booking.mapper;

import com.bookmyshow.booking.dto.response.BookingResponse;
import com.bookmyshow.booking.dto.response.BookingSeatResponse;
import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.BookingSeat;
import com.bookmyshow.booking.entity.Payment;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    BookingSeatResponse toSeatResponse(BookingSeat seat);

    List<BookingSeatResponse> toSeatResponses(List<BookingSeat> seats);

    default BookingResponse toResponse(Booking booking, Payment payment) {
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .showId(booking.getShowId())
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .idempotencyKey(booking.getIdempotencyKey())
                .seats(toSeatResponses(booking.getSeats()))
                .paymentStatus(payment != null ? payment.getStatus() : null)
                .transactionRef(payment != null ? payment.getTransactionRef() : null)
                .createdAt(booking.getCreatedAt())
                .confirmedAt(booking.getConfirmedAt())
                .build();
    }
}
