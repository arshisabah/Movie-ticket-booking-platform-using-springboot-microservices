package com.bookmyshow.movies.controller;

import com.bookmyshow.movies.dto.ApiResponse;
import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.request.UpdateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.dto.response.PageResponse;
import com.bookmyshow.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Tag(name = "Movies", description = "CRUD and search for movies")
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    @Operation(summary = "Create a new movie")
    public ResponseEntity<ApiResponse<MovieResponse>> create(@Valid @RequestBody CreateMovieRequest request) {
        MovieResponse response = movieService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Movie created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a movie by id")
    public ResponseEntity<ApiResponse<MovieResponse>> getById(@PathVariable Long id) {
        MovieResponse response = movieService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Movie fetched successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a movie")
    public ResponseEntity<ApiResponse<MovieResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateMovieRequest request) {
        MovieResponse response = movieService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Movie updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a movie")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        movieService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Movie deleted successfully", null));
    }

    @GetMapping
    @Operation(summary = "Search movies by title, genre and/or language, with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<MovieResponse>>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @PageableDefault(size = 20, sort = "releaseDate") Pageable pageable) {
        PageResponse<MovieResponse> response = movieService.search(title, genre, language, pageable);
        return ResponseEntity.ok(ApiResponse.success("Movies fetched successfully", response));
    }
}
