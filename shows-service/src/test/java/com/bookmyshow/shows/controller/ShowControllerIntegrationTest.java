package com.bookmyshow.shows.controller;

import com.bookmyshow.shows.client.MoviesServiceClient;
import com.bookmyshow.shows.client.ScreensServiceClient;
import com.bookmyshow.shows.client.dto.ExternalApiResponse;
import com.bookmyshow.shows.client.dto.MovieClientDto;
import com.bookmyshow.shows.client.dto.ScreenClientDto;
import com.bookmyshow.shows.dto.request.CreateShowRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShowControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MoviesServiceClient moviesServiceClient;

    @MockBean
    private ScreensServiceClient screensServiceClient;

    @Test
    void create_thenSearch_thenDelete_endToEnd() throws Exception {
        MovieClientDto movie = new MovieClientDto();
        movie.setId(1L);
        movie.setTitle("The Dark Knight");
        movie.setDuration(152);
        ExternalApiResponse<MovieClientDto> movieEnvelope = new ExternalApiResponse<>();
        movieEnvelope.setSuccess(true);
        movieEnvelope.setData(movie);
        when(moviesServiceClient.getMovieById(1L)).thenReturn(movieEnvelope);

        ScreenClientDto screen = new ScreenClientDto();
        screen.setId(2L);
        screen.setName("Screen 1");
        screen.setTheatreName("INOX Garuda Mall");
        screen.setCity("Bengaluru");
        screen.setTotalSeats(200);
        ExternalApiResponse<ScreenClientDto> screenEnvelope = new ExternalApiResponse<>();
        screenEnvelope.setSuccess(true);
        screenEnvelope.setData(screen);
        when(screensServiceClient.getScreenById(2L)).thenReturn(screenEnvelope);

        CreateShowRequest request = new CreateShowRequest();
        request.setMovieId(1L);
        request.setScreenId(2L);
        request.setShowTime(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0));
        request.setBasePrice(new BigDecimal("280.00"));

        String createResponse = mockMvc.perform(post("/api/v1/shows")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.movieTitle", is("The Dark Knight")))
                .andExpect(jsonPath("$.data.theatreName", is("INOX Garuda Mall")))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).path("data").path("id").asLong();

        mockMvc.perform(get("/api/v1/shows").param("city", "Bengaluru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)));

        // Same screen, overlapping time -> conflict
        CreateShowRequest overlapping = new CreateShowRequest();
        overlapping.setMovieId(1L);
        overlapping.setScreenId(2L);
        overlapping.setShowTime(request.getShowTime().plusMinutes(30));
        overlapping.setBasePrice(new BigDecimal("280.00"));

        mockMvc.perform(post("/api/v1/shows")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(overlapping)))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/shows/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/shows/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_shouldReturnValidationErrors_forMissingFields() throws Exception {
        CreateShowRequest invalid = new CreateShowRequest();

        mockMvc.perform(post("/api/v1/shows")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }
}
