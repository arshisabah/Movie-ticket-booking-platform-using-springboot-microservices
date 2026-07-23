package com.bookmyshow.seats.controller;

import com.bookmyshow.seats.client.ScreensServiceClient;
import com.bookmyshow.seats.client.ShowsServiceClient;
import com.bookmyshow.seats.client.dto.ExternalApiResponse;
import com.bookmyshow.seats.client.dto.ScreenClientDto;
import com.bookmyshow.seats.client.dto.ShowClientDto;
import com.bookmyshow.seats.dto.request.GenerateSeatsRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeatControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShowsServiceClient showsServiceClient;

    @MockBean
    private ScreensServiceClient screensServiceClient;

    private void stubShowAndScreen(long showId, long screenId, int totalSeats) {
        ShowClientDto show = new ShowClientDto();
        show.setId(showId);
        show.setScreenId(screenId);
        show.setBasePrice(new BigDecimal("240.00"));
        ExternalApiResponse<ShowClientDto> showEnvelope = new ExternalApiResponse<>();
        showEnvelope.setSuccess(true);
        showEnvelope.setData(show);
        when(showsServiceClient.getShowById(showId)).thenReturn(showEnvelope);

        ScreenClientDto screen = new ScreenClientDto();
        screen.setId(screenId);
        screen.setTotalSeats(totalSeats);
        ExternalApiResponse<ScreenClientDto> screenEnvelope = new ExternalApiResponse<>();
        screenEnvelope.setSuccess(true);
        screenEnvelope.setData(screen);
        when(screensServiceClient.getScreenById(screenId)).thenReturn(screenEnvelope);
    }

    @Test
    void generate_thenHold_thenConfirm_endToEnd() throws Exception {
        stubShowAndScreen(1L, 2L, 12);

        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setShowId(1L);

        mockMvc.perform(post("/api/v1/seats/generate")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.length()", is(12)));

        // Generating again for the same show is a conflict.
        mockMvc.perform(post("/api/v1/seats/generate")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        String searchResponse = mockMvc.perform(get("/api/v1/seats").param("showId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(12)))
                .andReturn().getResponse().getContentAsString();

        Long seatId = objectMapper.readTree(searchResponse).path("data").path("content").get(0).path("id").asLong();

        mockMvc.perform(post("/api/v1/seats/{id}/hold", seatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("LOCKED")));

        // Holding again while already LOCKED is a conflict.
        mockMvc.perform(post("/api/v1/seats/{id}/hold", seatId))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/seats/{id}/confirm", seatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("BOOKED")));

        // Releasing a BOOKED (not LOCKED) seat is a conflict.
        mockMvc.perform(post("/api/v1/seats/{id}/release", seatId))
                .andExpect(status().isConflict());
    }

    @Test
    void generate_shouldReturnValidationError_whenShowIdMissing() throws Exception {
        GenerateSeatsRequest invalid = new GenerateSeatsRequest();

        mockMvc.perform(post("/api/v1/seats/generate")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void getById_shouldReturnNotFound_whenSeatMissing() throws Exception {
        mockMvc.perform(get("/api/v1/seats/{id}", 99999))
                .andExpect(status().isNotFound());
    }
}
