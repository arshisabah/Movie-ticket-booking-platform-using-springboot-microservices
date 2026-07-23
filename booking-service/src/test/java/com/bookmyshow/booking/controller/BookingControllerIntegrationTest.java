package com.bookmyshow.booking.controller;

import com.bookmyshow.booking.client.SeatsServiceClient;
import com.bookmyshow.booking.client.ShowsServiceClient;
import com.bookmyshow.booking.client.UserServiceClient;
import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.SeatClientDto;
import com.bookmyshow.booking.client.dto.ShowClientDto;
import com.bookmyshow.booking.client.dto.UserClientDto;
import com.bookmyshow.booking.dto.request.CreateBookingRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "booking.payment-failure-rate=0")
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private ShowsServiceClient showsServiceClient;

    @MockBean
    private SeatsServiceClient seatsServiceClient;

    private void stubDependencies(long userId, long showId, long seatId, String label, String price) {
        UserClientDto user = new UserClientDto();
        user.setId(userId);
        user.setName("Jane Doe");
        ExternalApiResponse<UserClientDto> userEnvelope = new ExternalApiResponse<>();
        userEnvelope.setSuccess(true);
        userEnvelope.setData(user);
        when(userServiceClient.getUserById(userId)).thenReturn(userEnvelope);

        ShowClientDto show = new ShowClientDto();
        show.setId(showId);
        show.setScreenId(1L);
        ExternalApiResponse<ShowClientDto> showEnvelope = new ExternalApiResponse<>();
        showEnvelope.setSuccess(true);
        showEnvelope.setData(show);
        when(showsServiceClient.getShowById(showId)).thenReturn(showEnvelope);

        SeatClientDto seat = new SeatClientDto();
        seat.setId(seatId);
        seat.setShowId(showId);
        seat.setSeatLabel(label);
        seat.setPrice(new BigDecimal(price));
        seat.setStatus("AVAILABLE");
        ExternalApiResponse<SeatClientDto> seatEnvelope = new ExternalApiResponse<>();
        seatEnvelope.setSuccess(true);
        seatEnvelope.setData(seat);
        when(seatsServiceClient.getSeatById(seatId)).thenReturn(seatEnvelope);
    }

    @Test
    void create_shouldConfirmBooking_endToEnd() throws Exception {
        stubDependencies(1L, 1L, 100L, "A1", "220.00");

        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(1L);
        request.setShowId(1L);
        request.setSeatIds(List.of(100L));

        mockMvc.perform(post("/api/v1/bookings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status", is("CONFIRMED")))
                .andExpect(jsonPath("$.data.paymentStatus", is("SUCCESS")))
                .andExpect(jsonPath("$.data.totalAmount", is(220.00)));
    }

    @Test
    void create_shouldReturnSameBooking_whenRetriedWithSameIdempotencyKey() throws Exception {
        stubDependencies(2L, 1L, 101L, "A2", "220.00");

        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(2L);
        request.setShowId(1L);
        request.setSeatIds(List.of(101L));
        request.setIdempotencyKey("retry-key-1");

        String first = mockMvc.perform(post("/api/v1/bookings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long firstId = objectMapper.readTree(first).path("data").path("id").asLong();

        String second = mockMvc.perform(post("/api/v1/bookings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long secondId = objectMapper.readTree(second).path("data").path("id").asLong();

        org.assertj.core.api.Assertions.assertThat(secondId).isEqualTo(firstId);
    }

    @Test
    void create_shouldReturnValidationError_whenSeatIdsMissing() throws Exception {
        CreateBookingRequest invalid = new CreateBookingRequest();
        invalid.setUserId(1L);
        invalid.setShowId(1L);

        mockMvc.perform(post("/api/v1/bookings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    void getById_shouldReturnNotFound_whenBookingMissing() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/{id}", 99999))
                .andExpect(status().isNotFound());
    }
}
