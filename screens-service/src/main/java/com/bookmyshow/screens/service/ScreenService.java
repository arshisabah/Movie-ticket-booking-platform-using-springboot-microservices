package com.bookmyshow.screens.service;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.request.UpdateScreenRequest;
import com.bookmyshow.screens.dto.response.PageResponse;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.ScreenType;
import org.springframework.data.domain.Pageable;

public interface ScreenService {

    ScreenResponse create(CreateScreenRequest request);

    ScreenResponse getById(Long id);

    ScreenResponse update(Long id, UpdateScreenRequest request);

    void delete(Long id);

    PageResponse<ScreenResponse> search(String theatreName, String city, ScreenType screenType, Pageable pageable);
}
