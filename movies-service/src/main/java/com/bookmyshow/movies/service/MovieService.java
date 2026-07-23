package com.bookmyshow.movies.service;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.request.UpdateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface MovieService {

    MovieResponse create(CreateMovieRequest request);

    MovieResponse getById(Long id);

    MovieResponse update(Long id, UpdateMovieRequest request);

    void delete(Long id);

    PageResponse<MovieResponse> search(String title, String genre, String language, Pageable pageable);
}
