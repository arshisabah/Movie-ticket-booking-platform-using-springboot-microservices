package com.bookmyshow.seats.controller;

import com.bookmyshow.seats.dto.ApiResponse;
import com.bookmyshow.seats.dto.request.GenerateSeatsRequest;
import com.bookmyshow.seats.dto.response.PageResponse;
import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import com.bookmyshow.seats.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seats")
@RequiredArgsConstructor
@Tag(name = "Seats", description = "Generates a show's seat map and holds/confirms/releases individual seats")
public class SeatController {

    private final SeatService seatService;

    @PostMapping("/generate")
    @Operation(summary = "Generate the seat map for a show (validates showId/screenId via Feign; one-time per show)")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> generate(@Valid @RequestBody GenerateSeatsRequest request) {
        List<SeatResponse> response = seatService.generate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Seats generated successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a seat by id")
    public ResponseEntity<ApiResponse<SeatResponse>> getById(@PathVariable Long id) {
        SeatResponse response = seatService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Seat fetched successfully", response));
    }

    @GetMapping
    @Operation(summary = "Search a show's seats by status and/or category, with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<SeatResponse>>> search(
            @RequestParam Long showId,
            @RequestParam(required = false) SeatStatus status,
            @RequestParam(required = false) SeatCategory category,
            @PageableDefault(size = 50, sort = "rowLabel") Pageable pageable) {
        PageResponse<SeatResponse> response = seatService.search(showId, status, category, pageable);
        return ResponseEntity.ok(ApiResponse.success("Seats fetched successfully", response));
    }

    @PostMapping("/{id}/hold")
    @Operation(summary = "Hold a seat (AVAILABLE -> LOCKED) while a booking is in progress")
    public ResponseEntity<ApiResponse<SeatResponse>> hold(@PathVariable Long id) {
        SeatResponse response = seatService.hold(id);
        return ResponseEntity.ok(ApiResponse.success("Seat held successfully", response));
    }

    @PostMapping("/{id}/release")
    @Operation(summary = "Release a held seat back to AVAILABLE (LOCKED -> AVAILABLE)")
    public ResponseEntity<ApiResponse<SeatResponse>> release(@PathVariable Long id) {
        SeatResponse response = seatService.release(id);
        return ResponseEntity.ok(ApiResponse.success("Seat released successfully", response));
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm a held seat as booked (LOCKED -> BOOKED)")
    public ResponseEntity<ApiResponse<SeatResponse>> confirm(@PathVariable Long id) {
        SeatResponse response = seatService.confirm(id);
        return ResponseEntity.ok(ApiResponse.success("Seat confirmed successfully", response));
    }
}
