package com.bookmyshow.seats.service;

import com.bookmyshow.seats.client.ScreensServiceClient;
import com.bookmyshow.seats.client.ShowsServiceClient;
import com.bookmyshow.seats.client.dto.ExternalApiResponse;
import com.bookmyshow.seats.client.dto.ScreenClientDto;
import com.bookmyshow.seats.client.dto.ShowClientDto;
import com.bookmyshow.seats.dto.request.GenerateSeatsRequest;
import com.bookmyshow.seats.dto.response.SeatResponse;
import com.bookmyshow.seats.entity.Seat;
import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import com.bookmyshow.seats.exception.ResourceNotFoundException;
import com.bookmyshow.seats.exception.SeatUnavailableException;
import com.bookmyshow.seats.exception.SeatsAlreadyGeneratedException;
import com.bookmyshow.seats.mapper.SeatMapper;
import com.bookmyshow.seats.repository.SeatRepository;
import com.bookmyshow.seats.service.impl.SeatServiceImpl;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatServiceImplTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private SeatMapper seatMapper;

    @Mock
    private ShowsServiceClient showsServiceClient;

    @Mock
    private ScreensServiceClient screensServiceClient;

    private SeatServiceImpl seatService;

    @BeforeEach
    void setUp() {
        seatService = new SeatServiceImpl(seatRepository, seatMapper, showsServiceClient, screensServiceClient);
        ReflectionTestUtils.setField(seatService, "seatsPerRow", 10);
        ReflectionTestUtils.setField(seatService, "holdExpiryMinutes", 5);
        lenientMapperEcho();
    }

    private void lenientMapperEcho() {
        // Not stubbing here to keep tests strict per-scenario; each test stubs what it needs.
    }

    private ExternalApiResponse<ShowClientDto> showEnvelope(Long screenId, BigDecimal basePrice) {
        ShowClientDto dto = new ShowClientDto();
        dto.setId(1L);
        dto.setScreenId(screenId);
        dto.setBasePrice(basePrice);
        ExternalApiResponse<ShowClientDto> envelope = new ExternalApiResponse<>();
        envelope.setSuccess(true);
        envelope.setData(dto);
        return envelope;
    }

    private ExternalApiResponse<ScreenClientDto> screenEnvelope(Integer totalSeats) {
        ScreenClientDto dto = new ScreenClientDto();
        dto.setId(2L);
        dto.setTotalSeats(totalSeats);
        ExternalApiResponse<ScreenClientDto> envelope = new ExternalApiResponse<>();
        envelope.setSuccess(true);
        envelope.setData(dto);
        return envelope;
    }

    @Test
    void generate_shouldCreateSeatsAcrossRows_withCategoryTiers() {
        when(seatRepository.existsByShowId(1L)).thenReturn(false);
        when(showsServiceClient.getShowById(1L)).thenReturn(showEnvelope(2L, new BigDecimal("200.00")));
        when(screensServiceClient.getScreenById(2L)).thenReturn(screenEnvelope(25));
        when(seatRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));
        when(seatMapper.toResponse(any(Seat.class))).thenAnswer(inv -> {
            Seat s = inv.getArgument(0);
            return SeatResponse.builder().seatLabel(s.getSeatLabel()).category(s.getCategory()).price(s.getPrice()).build();
        });

        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setShowId(1L);

        List<SeatResponse> responses = seatService.generate(request);

        // 25 seats at 10/row -> 3 rows (A: 10, B: 10, C: 5)
        assertThat(responses).hasSize(25);
        assertThat(responses).extracting(SeatResponse::getSeatLabel)
                .contains("A1", "A10", "B1", "C1", "C5");

        ArgumentCaptor<List<Seat>> captor = ArgumentCaptor.forClass(List.class);
        verify(seatRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(25);
    }

    @Test
    void generate_shouldThrow_whenSeatsAlreadyGeneratedForShow() {
        when(seatRepository.existsByShowId(1L)).thenReturn(true);

        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setShowId(1L);

        assertThatThrownBy(() -> seatService.generate(request))
                .isInstanceOf(SeatsAlreadyGeneratedException.class);

        verifyNoInteractions(showsServiceClient, screensServiceClient);
    }

    @Test
    void generate_shouldThrowNotFound_whenShowMissing() {
        when(seatRepository.existsByShowId(1L)).thenReturn(false);
        Request feignRequest = Request.create(Request.HttpMethod.GET, "/api/v1/shows/1",
                java.util.Collections.emptyMap(), null, new RequestTemplate());
        when(showsServiceClient.getShowById(1L)).thenThrow(
                new FeignException.NotFound("not found", feignRequest, null, null));

        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setShowId(1L);

        assertThatThrownBy(() -> seatService.generate(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Show");
    }

    @Test
    void hold_shouldLockSeat_whenAvailable() {
        Seat seat = Seat.builder().id(5L).seatLabel("A1").status(SeatStatus.AVAILABLE).build();
        when(seatRepository.findById(5L)).thenReturn(Optional.of(seat));
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatMapper.toResponse(any(Seat.class))).thenAnswer(inv -> {
            Seat s = inv.getArgument(0);
            return SeatResponse.builder().id(s.getId()).status(s.getStatus()).build();
        });

        SeatResponse response = seatService.hold(5L);

        assertThat(response.getStatus()).isEqualTo(SeatStatus.LOCKED);
        assertThat(seat.getLockedAt()).isNotNull();
    }

    @Test
    void hold_shouldThrow_whenSeatNotAvailable() {
        Seat seat = Seat.builder().id(5L).seatLabel("A1").status(SeatStatus.BOOKED).build();
        when(seatRepository.findById(5L)).thenReturn(Optional.of(seat));

        assertThatThrownBy(() -> seatService.hold(5L))
                .isInstanceOf(SeatUnavailableException.class);

        verify(seatRepository, never()).save(any());
    }

    @Test
    void confirm_shouldThrow_whenSeatNotLocked() {
        Seat seat = Seat.builder().id(5L).seatLabel("A1").status(SeatStatus.AVAILABLE).build();
        when(seatRepository.findById(5L)).thenReturn(Optional.of(seat));

        assertThatThrownBy(() -> seatService.confirm(5L))
                .isInstanceOf(SeatUnavailableException.class);
    }

    @Test
    void release_shouldUnlockSeat_whenLocked() {
        Seat seat = Seat.builder().id(5L).seatLabel("A1").status(SeatStatus.LOCKED).lockedAt(LocalDateTime.now()).build();
        when(seatRepository.findById(5L)).thenReturn(Optional.of(seat));
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatMapper.toResponse(any(Seat.class))).thenAnswer(inv -> {
            Seat s = inv.getArgument(0);
            return SeatResponse.builder().id(s.getId()).status(s.getStatus()).build();
        });

        SeatResponse response = seatService.release(5L);

        assertThat(response.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedAt()).isNull();
    }

    @Test
    void getById_shouldThrowNotFound_whenSeatMissing() {
        when(seatRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> seatService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void releaseExpiredHolds_shouldResetOnlyStaleLockedSeats() {
        Seat stale = Seat.builder().id(1L).status(SeatStatus.LOCKED).lockedAt(LocalDateTime.now().minusMinutes(10)).build();
        when(seatRepository.findByStatusAndLockedAtBefore(org.mockito.ArgumentMatchers.eq(SeatStatus.LOCKED), any()))
                .thenReturn(List.of(stale));
        when(seatRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        int released = seatService.releaseExpiredHolds();

        assertThat(released).isEqualTo(1);
        assertThat(stale.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(stale.getLockedAt()).isNull();
    }
}
