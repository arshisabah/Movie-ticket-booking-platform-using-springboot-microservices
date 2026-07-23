package com.bookmyshow.shows.service;

import com.bookmyshow.shows.client.MoviesServiceClient;
import com.bookmyshow.shows.client.ScreensServiceClient;
import com.bookmyshow.shows.client.dto.ExternalApiResponse;
import com.bookmyshow.shows.client.dto.MovieClientDto;
import com.bookmyshow.shows.client.dto.ScreenClientDto;
import com.bookmyshow.shows.dto.request.CreateShowRequest;
import com.bookmyshow.shows.dto.request.UpdateShowRequest;
import com.bookmyshow.shows.dto.response.ShowResponse;
import com.bookmyshow.shows.entity.Show;
import com.bookmyshow.shows.exception.ResourceNotFoundException;
import com.bookmyshow.shows.exception.ShowOverlapException;
import com.bookmyshow.shows.mapper.ShowMapper;
import com.bookmyshow.shows.repository.ShowRepository;
import com.bookmyshow.shows.service.impl.ShowServiceImpl;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShowServiceImplTest {

    @Mock
    private ShowRepository showRepository;

    @Mock
    private ShowMapper showMapper;

    @Mock
    private MoviesServiceClient moviesServiceClient;

    @Mock
    private ScreensServiceClient screensServiceClient;

    @InjectMocks
    private ShowServiceImpl showService;

    private CreateShowRequest createRequest;
    private MovieClientDto movie;
    private ScreenClientDto screen;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(showService, "screenTurnaroundMinutes", 15);

        createRequest = new CreateShowRequest();
        createRequest.setMovieId(1L);
        createRequest.setScreenId(2L);
        createRequest.setShowTime(LocalDateTime.now().plusDays(1));
        createRequest.setBasePrice(new BigDecimal("250.00"));

        movie = new MovieClientDto();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDuration(148);

        screen = new ScreenClientDto();
        screen.setId(2L);
        screen.setName("Screen 1");
        screen.setTheatreName("PVR Forum Mall");
        screen.setCity("Bengaluru");
        screen.setTotalSeats(180);
    }

    private ExternalApiResponse<MovieClientDto> movieEnvelope() {
        ExternalApiResponse<MovieClientDto> envelope = new ExternalApiResponse<>();
        envelope.setSuccess(true);
        envelope.setData(movie);
        return envelope;
    }

    private ExternalApiResponse<ScreenClientDto> screenEnvelope() {
        ExternalApiResponse<ScreenClientDto> envelope = new ExternalApiResponse<>();
        envelope.setSuccess(true);
        envelope.setData(screen);
        return envelope;
    }

    @Test
    void create_shouldSaveShow_whenNoOverlapAndValidReferences() {
        when(moviesServiceClient.getMovieById(1L)).thenReturn(movieEnvelope());
        when(screensServiceClient.getScreenById(2L)).thenReturn(screenEnvelope());
        when(showRepository.findOverlapping(eq(2L), any(), any(), isNull())).thenReturn(List.of());
        when(showRepository.save(any(Show.class))).thenAnswer(inv -> inv.getArgument(0));
        when(showMapper.toResponse(any(Show.class))).thenReturn(ShowResponse.builder().id(10L).movieTitle("Inception").build());

        ShowResponse response = showService.create(createRequest);

        assertThat(response.getMovieTitle()).isEqualTo("Inception");
        verify(showRepository).save(any(Show.class));
    }

    @Test
    void create_shouldThrowOverlap_whenScreenAlreadyBooked() {
        when(moviesServiceClient.getMovieById(1L)).thenReturn(movieEnvelope());
        when(screensServiceClient.getScreenById(2L)).thenReturn(screenEnvelope());
        when(showRepository.findOverlapping(eq(2L), any(), any(), isNull()))
                .thenReturn(List.of(Show.builder().id(5L).build()));

        assertThatThrownBy(() -> showService.create(createRequest))
                .isInstanceOf(ShowOverlapException.class);

        verify(showRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenMovieMissing() {
        Request feignRequest = Request.create(Request.HttpMethod.GET, "/api/v1/movies/1",
                java.util.Collections.emptyMap(), null, new RequestTemplate());
        when(moviesServiceClient.getMovieById(1L)).thenThrow(
                new FeignException.NotFound("not found", feignRequest, null, null));

        assertThatThrownBy(() -> showService.create(createRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Movie");

        verifyNoInteractions(showRepository);
    }

    @Test
    void getById_shouldThrowNotFound_whenShowMissing() {
        when(showRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> showService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_shouldPreserveRuntimeWindow_whenRescheduled() {
        LocalDateTime originalStart = LocalDateTime.now().plusDays(2);
        Show existing = Show.builder()
                .id(7L)
                .movieId(1L)
                .movieTitle("Inception")
                .screenId(2L)
                .theatreName("PVR Forum Mall")
                .city("Bengaluru")
                .showTime(originalStart)
                .endTime(originalStart.plusMinutes(163))
                .basePrice(new BigDecimal("250.00"))
                .build();

        UpdateShowRequest updateRequest = new UpdateShowRequest();
        LocalDateTime newStart = originalStart.plusHours(3);
        updateRequest.setShowTime(newStart);
        updateRequest.setBasePrice(new BigDecimal("300.00"));

        when(showRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(showRepository.findOverlapping(eq(2L), any(), any(), eq(7L))).thenReturn(List.of());
        when(showRepository.save(any(Show.class))).thenAnswer(inv -> inv.getArgument(0));
        when(showMapper.toResponse(any(Show.class))).thenAnswer(inv -> {
            Show s = inv.getArgument(0);
            return ShowResponse.builder().id(s.getId()).showTime(s.getShowTime()).endTime(s.getEndTime()).build();
        });

        ShowResponse response = showService.update(7L, updateRequest);

        assertThat(response.getShowTime()).isEqualTo(newStart);
        assertThat(response.getEndTime()).isEqualTo(newStart.plusMinutes(163));
    }

    @Test
    void delete_shouldThrowNotFound_whenShowMissing() {
        when(showRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> showService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(showRepository, never()).delete(any());
    }
}
