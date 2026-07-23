package com.bookmyshow.user.controller;

import com.bookmyshow.user.dto.ApiResponse;
import com.bookmyshow.user.dto.request.LoginRequest;
import com.bookmyshow.user.dto.request.RegisterRequest;
import com.bookmyshow.user.dto.request.UpdateUserRequest;
import com.bookmyshow.user.dto.response.PageResponse;
import com.bookmyshow.user.dto.response.UserResponse;
import com.bookmyshow.user.service.UserService;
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
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "Registration, login, and profile management")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate a user with email and password")
    public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest request) {
        UserResponse response = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user's profile by id")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        UserResponse response = userService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a user's profile")
    public ResponseEntity<ApiResponse<UserResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", response));
    }

    @GetMapping
    @Operation(summary = "List users with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAll(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        PageResponse<UserResponse> response = userService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.success("Users fetched successfully", response));
    }
}
