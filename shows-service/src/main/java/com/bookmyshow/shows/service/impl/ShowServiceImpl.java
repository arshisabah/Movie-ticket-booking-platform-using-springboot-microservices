package com.bookmyshow.shows.service.impl;

import com.bookmyshow.shows.client.MoviesServiceClient;
import com.bookmyshow.shows.client.ScreensServiceClient;
import com.bookmyshow.shows.client.dto.ExternalApiResponse;
import com.bookmyshow.shows.client.dto.MovieClientDto;
import com.bookmyshow.shows.client.dto.ScreenClientDto;
import com.bookmyshow.shows.dto.request.CreateShowRequest;
import com.bookmyshow.shows.dto.request.UpdateShowRequest;
import com.bookmyshow.shows.dto.response.PageResponse;
import com.bookmyshow.shows.dto.response.ShowResponse;
import com.bookmyshow.shows.entity.Show;
import com.bookmyshow.shows.exception.ResourceNotFoundException;
import com.bookmyshow.shows.exception.ShowOverlapException;
import com.bookmyshow.shows.mapper.ShowMapper;
import com.bookmyshow.shows.repository.ShowRepository;
import com.bookmyshow.shows.service.ShowService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;
    private final ShowMapper showMapper;
    private final MoviesServiceClient moviesServiceClient;
    private final ScreensServiceClient screensServiceClient;

    @Value("${shows.screen-turnaround-minutes:15}")
    private int screenTurnaroundMinutes;

    @Override
    @Transactional
    public ShowResponse create(CreateShowRequest request) {
        MovieClientDto movie = fetchMovie(request.getMovieId());
        ScreenClientDto screen = fetchScreen(request.getScreenId());

        LocalDateTime start = request.getShowTime();
        LocalDateTime end = start.plusMinutes(movie.getDuration() + screenTurnaroundMinutes);

        rejectOverlap(screen.getId(), start, end, null);

        Show show = Show.builder()
                .movieId(movie.getId())
                .movieTitle(movie.getTitle())
                .screenId(screen.getId())
                .theatreName(screen.getTheatreName())
                .city(screen.getCity())
                .showTime(start)
                .endTime(end)
                .basePrice(request.getBasePrice())
                .build();

        Show saved = showRepository.save(show);
        log.info("Created show id={} movie='{}' screen={} at {}", saved.getId(), saved.getMovieTitle(), saved.getScreenId(), saved.getShowTime());
        return showMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShowResponse getById(Long id) {
        return showMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public ShowResponse update(Long id, UpdateShowRequest request) {
        Show show = findOrThrow(id);

        Duration runtimePlusBuffer = Duration.between(show.getShowTime(), show.getEndTime());
        LocalDateTime newStart = request.getShowTime();
        LocalDateTime newEnd = newStart.plus(runtimePlusBuffer);

        rejectOverlap(show.getScreenId(), newStart, newEnd, show.getId());

        show.setShowTime(newStart);
        show.setEndTime(newEnd);
        show.setBasePrice(request.getBasePrice());

        Show saved = showRepository.save(show);
        log.info("Updated show id={}", saved.getId());
        return showMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Show show = findOrThrow(id);
        showRepository.delete(show);
        log.info("Deleted show id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> search(Long movieId, Long screenId, String city, LocalDate date, Pageable pageable) {
        LocalDateTime dayStart = date != null ? date.atStartOfDay() : null;
        LocalDateTime dayEnd = date != null ? date.plusDays(1).atStartOfDay() : null;

        Page<ShowResponse> page = showRepository
                .search(movieId, screenId, blankToNull(city), dayStart, dayEnd, pageable)
                .map(showMapper::toResponse);
        return PageResponse.from(page);
    }

    private void rejectOverlap(Long screenId, LocalDateTime start, LocalDateTime end, Long excludeShowId) {
        List<Show> overlapping = showRepository.findOverlapping(screenId, start, end, excludeShowId);
        if (!overlapping.isEmpty()) {
            throw new ShowOverlapException(
                    "Screen " + screenId + " already has a show scheduled in that window (including turnaround buffer)");
        }
    }

    private MovieClientDto fetchMovie(Long movieId) {
        try {
            ExternalApiResponse<MovieClientDto> response = moviesServiceClient.getMovieById(movieId);
            return response.getData();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }
    }

    private ScreenClientDto fetchScreen(Long screenId) {
        try {
            ExternalApiResponse<ScreenClientDto> response = screensServiceClient.getScreenById(screenId);
            return response.getData();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Screen not found with id: " + screenId);
        }
    }

    private Show findOrThrow(Long id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
