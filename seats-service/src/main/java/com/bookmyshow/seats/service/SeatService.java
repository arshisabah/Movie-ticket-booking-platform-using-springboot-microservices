package com.bookmyshow.seats.service;

import com.bookmyshow.seats.dto.request.GenerateSeatsRequest;
import com.bookmyshow.seats.dto.response.PageResponse;
import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SeatService {

    List<SeatResponse> generate(GenerateSeatsRequest request);

    SeatResponse getById(Long id);

    PageResponse<SeatResponse> search(Long showId, SeatStatus status, SeatCategory category, Pageable pageable);

    SeatResponse hold(Long id);

    SeatResponse release(Long id);

    SeatResponse confirm(Long id);

    /** Releases seats LOCKED past the configured hold-expiry window; called by the scheduler. */
    int releaseExpiredHolds();
}
