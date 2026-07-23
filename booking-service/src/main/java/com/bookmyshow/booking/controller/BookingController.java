package com.bookmyshow.booking.controller;

import com.bookmyshow.booking.dto.ApiResponse;
import com.bookmyshow.booking.dto.request.CreateBookingRequest;
import com.bookmyshow.booking.dto.response.BookingResponse;
import com.bookmyshow.booking.dto.response.PageResponse;
import com.bookmyshow.booking.entity.BookingStatus;
import com.bookmyshow.booking.service.BookingService;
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
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Validates a user/show/seats, holds the seats, simulates payment, and confirms or unwinds the booking")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a booking: validates user/show/seats via Feign, holds seats, simulates payment, then confirms (BOOKED) or releases (AVAILABLE) accordingly")
    public ResponseEntity<ApiResponse<BookingResponse>> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse response = bookingService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking processed", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a booking by id")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable Long id) {
        BookingResponse response = bookingService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking fetched successfully", response));
    }

    @GetMapping
    @Operation(summary = "Search bookings by user and/or show and/or status, with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> search(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long showId,
            @RequestParam(required = false) BookingStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        PageResponse<BookingResponse> response = bookingService.search(userId, showId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully", response));
    }
}
