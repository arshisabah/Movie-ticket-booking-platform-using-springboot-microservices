package com.bookmyshow.shows.controller;

import com.bookmyshow.shows.dto.ApiResponse;
import com.bookmyshow.shows.dto.request.CreateShowRequest;
import com.bookmyshow.shows.dto.request.UpdateShowRequest;
import com.bookmyshow.shows.dto.response.PageResponse;
import com.bookmyshow.shows.dto.response.ShowResponse;
import com.bookmyshow.shows.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/shows")
@RequiredArgsConstructor
@Tag(name = "Shows", description = "Schedules a movie on a screen at a given time; validates both via Feign")
public class ShowController {

    private final ShowService showService;

    @PostMapping
    @Operation(summary = "Schedule a new show (validates movieId and screenId against their services)")
    public ResponseEntity<ApiResponse<ShowResponse>> create(@Valid @RequestBody CreateShowRequest request) {
        ShowResponse response = showService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Show created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a show by id")
    public ResponseEntity<ApiResponse<ShowResponse>> getById(@PathVariable Long id) {
        ShowResponse response = showService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Show fetched successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reschedule or reprice a show")
    public ResponseEntity<ApiResponse<ShowResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateShowRequest request) {
        ShowResponse response = showService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Show updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel/delete a show")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        showService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Show deleted successfully", null));
    }

    @GetMapping
    @Operation(summary = "Search shows by movie, screen, city and/or date, with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<ShowResponse>>> search(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long screenId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PageableDefault(size = 20, sort = "showTime") Pageable pageable) {
        PageResponse<ShowResponse> response = showService.search(movieId, screenId, city, date, pageable);
        return ResponseEntity.ok(ApiResponse.success("Shows fetched successfully", response));
    }
}
