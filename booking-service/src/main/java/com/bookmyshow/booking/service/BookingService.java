package com.bookmyshow.booking.service;

import com.bookmyshow.booking.dto.request.CreateBookingRequest;
import com.bookmyshow.booking.dto.response.BookingResponse;
import com.bookmyshow.booking.dto.response.PageResponse;
import com.bookmyshow.booking.entity.BookingStatus;
import org.springframework.data.domain.Pageable;

public interface BookingService {

    BookingResponse create(CreateBookingRequest request);

    BookingResponse getById(Long id);

    PageResponse<BookingResponse> search(Long userId, Long showId, BookingStatus status, Pageable pageable);
}
