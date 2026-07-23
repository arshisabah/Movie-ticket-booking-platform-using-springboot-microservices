package com.bookmyshow.movies.controller;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.entity.Certificate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_thenSearch_thenDelete_endToEnd() throws Exception {
        CreateMovieRequest request = new CreateMovieRequest();
        request.setTitle("The Dark Knight");
        request.setLanguage("English");
        request.setGenre("Action");
        request.setDuration(152);
        request.setCertificate(Certificate.UA);
        request.setReleaseDate(LocalDate.of(2008, 7, 18));
        request.setDescription("Batman faces the Joker.");

        String createResponse = mockMvc.perform(post("/api/v1/movies")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title", is("The Dark Knight")))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).path("data").path("id").asLong();

        mockMvc.perform(get("/api/v1/movies").param("title", "dark knight"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title", is("The Dark Knight")));

        mockMvc.perform(get("/api/v1/movies").param("genre", "Action"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)));

        mockMvc.perform(delete("/api/v1/movies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/movies/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_shouldReturnValidationErrors_forMissingFields() throws Exception {
        CreateMovieRequest invalid = new CreateMovieRequest();

        mockMvc.perform(post("/api/v1/movies")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }
}
