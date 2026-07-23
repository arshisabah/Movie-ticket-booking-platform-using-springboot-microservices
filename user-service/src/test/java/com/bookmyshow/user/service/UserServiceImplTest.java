package com.bookmyshow.user.service;

import com.bookmyshow.user.dto.request.LoginRequest;
import com.bookmyshow.user.dto.request.RegisterRequest;
import com.bookmyshow.user.dto.response.UserResponse;
import com.bookmyshow.user.entity.User;
import com.bookmyshow.user.exception.DuplicateResourceException;
import com.bookmyshow.user.exception.InvalidCredentialsException;
import com.bookmyshow.user.exception.ResourceNotFoundException;
import com.bookmyshow.user.mapper.UserMapper;
import com.bookmyshow.user.repository.UserRepository;
import com.bookmyshow.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane@example.com")
                .phone("9876543210")
                .password("hashed-password")
                .city("Bengaluru")
                .build();

        registerRequest = new RegisterRequest();
        registerRequest.setName("Jane Doe");
        registerRequest.setEmail("jane@example.com");
        registerRequest.setPhone("9876543210");
        registerRequest.setPassword("plain-password");
        registerRequest.setCity("Bengaluru");
    }

    @Test
    void register_shouldSaveUser_whenEmailNotTaken() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(
                UserResponse.builder().id(1L).name("Jane Doe").email("jane@example.com").build());

        UserResponse response = userService.register(registerRequest);

        assertThat(response.getId()).isEqualTo(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowDuplicate_whenEmailAlreadyExists() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> userService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining(registerRequest.getEmail());

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldSucceed_withCorrectCredentials() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("jane@example.com");
        loginRequest.setPassword("plain-password");

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain-password", "hashed-password")).thenReturn(true);
        when(userMapper.toResponse(user)).thenReturn(
                UserResponse.builder().id(1L).email("jane@example.com").build());

        UserResponse response = userService.login(loginRequest);

        assertThat(response.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    void login_shouldThrowInvalidCredentials_whenPasswordWrong() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("jane@example.com");
        loginRequest.setPassword("wrong-password");

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> userService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_shouldThrowInvalidCredentials_whenEmailNotFound() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("missing@example.com");
        loginRequest.setPassword("whatever");

        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void getById_shouldThrowNotFound_whenUserMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
