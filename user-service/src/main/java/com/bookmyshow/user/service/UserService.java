package com.bookmyshow.user.service;

import com.bookmyshow.user.dto.request.LoginRequest;
import com.bookmyshow.user.dto.request.RegisterRequest;
import com.bookmyshow.user.dto.request.UpdateUserRequest;
import com.bookmyshow.user.dto.response.PageResponse;
import com.bookmyshow.user.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse login(LoginRequest request);

    UserResponse getById(Long id);

    UserResponse update(Long id, UpdateUserRequest request);

    PageResponse<UserResponse> getAll(Pageable pageable);
}
