package com.bookmyshow.screens.controller;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.entity.ScreenType;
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
class ScreenControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_thenSearch_thenDelete_endToEnd() throws Exception {
        CreateScreenRequest request = new CreateScreenRequest();
        request.setName("Screen 4");
        request.setTheatreName("INOX Garuda Mall");
        request.setCity("Bengaluru");
        request.setTotalSeats(220);
        request.setScreenType(ScreenType.PREMIUM);

        String createResponse = mockMvc.perform(post("/api/v1/screens")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name", is("Screen 4")))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).path("data").path("id").asLong();

        mockMvc.perform(get("/api/v1/screens").param("theatreName", "garuda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].theatreName", is("INOX Garuda Mall")));

        mockMvc.perform(get("/api/v1/screens").param("city", "Bengaluru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)));

        mockMvc.perform(delete("/api/v1/screens/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/screens/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_shouldReturnConflict_whenDuplicateScreenForTheatre() throws Exception {
        CreateScreenRequest request = new CreateScreenRequest();
        request.setName("Screen 1");
        request.setTheatreName("PVR Orion Mall");
        request.setCity("Bengaluru");
        request.setTotalSeats(150);
        request.setScreenType(ScreenType.STANDARD);

        mockMvc.perform(post("/api/v1/screens")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/screens")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void create_shouldReturnValidationErrors_forMissingFields() throws Exception {
        CreateScreenRequest invalid = new CreateScreenRequest();

        mockMvc.perform(post("/api/v1/screens")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }
}
