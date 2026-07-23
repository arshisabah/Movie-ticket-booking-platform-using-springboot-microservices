package com.bookmyshow.shows.service;

import com.bookmyshow.shows.dto.request.CreateShowRequest;
import com.bookmyshow.shows.dto.request.UpdateShowRequest;
import com.bookmyshow.shows.dto.response.PageResponse;
import com.bookmyshow.shows.dto.response.ShowResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface ShowService {

    ShowResponse create(CreateShowRequest request);

    ShowResponse getById(Long id);

    ShowResponse update(Long id, UpdateShowRequest request);

    void delete(Long id);

    PageResponse<ShowResponse> search(Long movieId, Long screenId, String city, LocalDate date, Pageable pageable);
}
