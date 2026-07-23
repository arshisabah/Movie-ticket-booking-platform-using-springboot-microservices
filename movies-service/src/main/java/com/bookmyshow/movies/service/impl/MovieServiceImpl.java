package com.bookmyshow.movies.service.impl;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.request.UpdateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.dto.response.PageResponse;
import com.bookmyshow.movies.entity.Movie;
import com.bookmyshow.movies.exception.ResourceNotFoundException;
import com.bookmyshow.movies.mapper.MovieMapper;
import com.bookmyshow.movies.repository.MovieRepository;
import com.bookmyshow.movies.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    @Override
    @Transactional
    public MovieResponse create(CreateMovieRequest request) {
        Movie movie = movieMapper.toEntity(request);
        Movie saved = movieRepository.save(movie);
        log.info("Created movie id={} title='{}'", saved.getId(), saved.getTitle());
        return movieMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponse getById(Long id) {
        Movie movie = findOrThrow(id);
        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional
    public MovieResponse update(Long id, UpdateMovieRequest request) {
        Movie movie = findOrThrow(id);
        movieMapper.updateEntityFromRequest(request, movie);
        Movie saved = movieRepository.save(movie);
        log.info("Updated movie id={}", saved.getId());
        return movieMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Movie movie = findOrThrow(id);
        movieRepository.delete(movie);
        log.info("Deleted movie id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> search(String title, String genre, String language, Pageable pageable) {
        Page<MovieResponse> page = movieRepository
                .search(blankToNull(title), blankToNull(genre), blankToNull(language), pageable)
                .map(movieMapper::toResponse);
        return PageResponse.from(page);
    }

    private Movie findOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
