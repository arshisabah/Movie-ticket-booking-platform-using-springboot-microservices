package com.bookmyshow.user.service.impl;

import com.bookmyshow.user.dto.request.LoginRequest;
import com.bookmyshow.user.dto.request.RegisterRequest;
import com.bookmyshow.user.dto.request.UpdateUserRequest;
import com.bookmyshow.user.dto.response.PageResponse;
import com.bookmyshow.user.dto.response.UserResponse;
import com.bookmyshow.user.entity.User;
import com.bookmyshow.user.exception.DuplicateResourceException;
import com.bookmyshow.user.exception.InvalidCredentialsException;
import com.bookmyshow.user.exception.ResourceNotFoundException;
import com.bookmyshow.user.mapper.UserMapper;
import com.bookmyshow.user.repository.UserRepository;
import com.bookmyshow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor // constructor injection, no field injection anywhere
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with email '" + request.getEmail() + "' already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .city(request.getCity())
                .build();

        User saved = userRepository.save(user);
        log.info("Registered new user with id={}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        log.info("User id={} logged in", user.getId());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userMapper.updateEntityFromRequest(request, user);
        // Optimistic locking (@Version on the entity) protects this save from
        // silently overwriting a concurrent update to the same profile.
        User saved = userRepository.save(user);
        log.info("Updated profile for user id={}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable).map(userMapper::toResponse);
        return PageResponse.from(page);
    }
}
