package com.bookmyshow.screens.service.impl;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.request.UpdateScreenRequest;
import com.bookmyshow.screens.dto.response.PageResponse;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.Screen;
import com.bookmyshow.screens.entity.ScreenType;
import com.bookmyshow.screens.exception.DuplicateResourceException;
import com.bookmyshow.screens.exception.ResourceNotFoundException;
import com.bookmyshow.screens.mapper.ScreenMapper;
import com.bookmyshow.screens.repository.ScreenRepository;
import com.bookmyshow.screens.service.ScreenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScreenServiceImpl implements ScreenService {

    private final ScreenRepository screenRepository;
    private final ScreenMapper screenMapper;

    @Override
    @Transactional
    public ScreenResponse create(CreateScreenRequest request) {
        if (screenRepository.existsByTheatreNameIgnoreCaseAndNameIgnoreCase(request.getTheatreName(), request.getName())) {
            throw new DuplicateResourceException(
                    "Screen '" + request.getName() + "' already exists for theatre '" + request.getTheatreName() + "'");
        }
        Screen screen = screenMapper.toEntity(request);
        Screen saved = screenRepository.save(screen);
        log.info("Created screen id={} name='{}' theatre='{}'", saved.getId(), saved.getName(), saved.getTheatreName());
        return screenMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ScreenResponse getById(Long id) {
        Screen screen = findOrThrow(id);
        return screenMapper.toResponse(screen);
    }

    @Override
    @Transactional
    public ScreenResponse update(Long id, UpdateScreenRequest request) {
        Screen screen = findOrThrow(id);

        boolean renaming = !screen.getTheatreName().equalsIgnoreCase(request.getTheatreName())
                || !screen.getName().equalsIgnoreCase(request.getName());
        if (renaming && screenRepository.existsByTheatreNameIgnoreCaseAndNameIgnoreCase(
                request.getTheatreName(), request.getName())) {
            throw new DuplicateResourceException(
                    "Screen '" + request.getName() + "' already exists for theatre '" + request.getTheatreName() + "'");
        }

        screenMapper.updateEntityFromRequest(request, screen);
        Screen saved = screenRepository.save(screen);
        log.info("Updated screen id={}", saved.getId());
        return screenMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Screen screen = findOrThrow(id);
        screenRepository.delete(screen);
        log.info("Deleted screen id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScreenResponse> search(String theatreName, String city, ScreenType screenType, Pageable pageable) {
        Page<ScreenResponse> page = screenRepository
                .search(blankToNull(theatreName), blankToNull(city), screenType, pageable)
                .map(screenMapper::toResponse);
        return PageResponse.from(page);
    }

    private Screen findOrThrow(Long id) {
        return screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id: " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
