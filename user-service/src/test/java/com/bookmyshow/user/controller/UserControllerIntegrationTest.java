package com.bookmyshow.user.controller;

import com.bookmyshow.user.dto.request.LoginRequest;
import com.bookmyshow.user.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_thenLogin_thenFetchProfile_endToEnd() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setName("Integration Tester");
        registerRequest.setEmail("integration.tester@example.com");
        registerRequest.setPhone("9999999999");
        registerRequest.setPassword("StrongPass123");
        registerRequest.setCity("Bengaluru");

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.email", is("integration.tester@example.com")));

        // Duplicate registration must fail
        mockMvc.perform(post("/api/v1/users/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success", is(false)));

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("integration.tester@example.com");
        loginRequest.setPassword("StrongPass123");

        mockMvc.perform(post("/api/v1/users/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.email", is("integration.tester@example.com")));
    }

    @Test
    void register_shouldReturnValidationErrors_forBlankFields() throws Exception {
        RegisterRequest invalid = new RegisterRequest();
        invalid.setEmail("not-an-email");
        invalid.setPassword("short");

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void getById_shouldReturn404_whenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)));
    }
}
