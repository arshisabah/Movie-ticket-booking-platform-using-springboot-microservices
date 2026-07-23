package com.bookmyshow.screens.controller;

import com.bookmyshow.screens.dto.ApiResponse;
import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.request.UpdateScreenRequest;
import com.bookmyshow.screens.dto.response.PageResponse;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.ScreenType;
import com.bookmyshow.screens.service.ScreenService;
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
@RequestMapping("/api/v1/screens")
@RequiredArgsConstructor
@Tag(name = "Screens", description = "CRUD for cinema screens")
public class ScreenController {

    private final ScreenService screenService;

    @PostMapping
    @Operation(summary = "Create a new screen")
    public ResponseEntity<ApiResponse<ScreenResponse>> create(@Valid @RequestBody CreateScreenRequest request) {
        ScreenResponse response = screenService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Screen created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a screen by id")
    public ResponseEntity<ApiResponse<ScreenResponse>> getById(@PathVariable Long id) {
        ScreenResponse response = screenService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Screen fetched successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a screen")
    public ResponseEntity<ApiResponse<ScreenResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateScreenRequest request) {
        ScreenResponse response = screenService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Screen updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a screen")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        screenService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Screen deleted successfully", null));
    }

    @GetMapping
    @Operation(summary = "Search screens by theatre name and/or city and/or screen type, with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<ScreenResponse>>> search(
            @RequestParam(required = false) String theatreName,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) ScreenType screenType,
            @PageableDefault(size = 20, sort = "theatreName") Pageable pageable) {
        PageResponse<ScreenResponse> response = screenService.search(theatreName, city, screenType, pageable);
        return ResponseEntity.ok(ApiResponse.success("Screens fetched successfully", response));
    }
}
