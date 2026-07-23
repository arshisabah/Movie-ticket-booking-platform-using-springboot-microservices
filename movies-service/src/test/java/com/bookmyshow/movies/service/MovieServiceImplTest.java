package com.bookmyshow.movies.service;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.entity.Certificate;
import com.bookmyshow.movies.entity.Movie;
import com.bookmyshow.movies.exception.ResourceNotFoundException;
import com.bookmyshow.movies.mapper.MovieMapper;
import com.bookmyshow.movies.repository.MovieRepository;
import com.bookmyshow.movies.service.impl.MovieServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private MovieMapper movieMapper;

    @InjectMocks
    private MovieServiceImpl movieService;

    private Movie movie;
    private CreateMovieRequest createRequest;

    @BeforeEach
    void setUp() {
        movie = Movie.builder()
                .id(1L)
                .title("Inception")
                .language("English")
                .genre("Sci-Fi")
                .duration(148)
                .certificate(Certificate.UA)
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        createRequest = new CreateMovieRequest();
        createRequest.setTitle("Inception");
        createRequest.setLanguage("English");
        createRequest.setGenre("Sci-Fi");
        createRequest.setDuration(148);
        createRequest.setCertificate(Certificate.UA);
        createRequest.setReleaseDate(LocalDate.of(2010, 7, 16));
    }

    @Test
    void create_shouldSaveAndReturnMovie() {
        when(movieMapper.toEntity(createRequest)).thenReturn(movie);
        when(movieRepository.save(movie)).thenReturn(movie);
        when(movieMapper.toResponse(movie)).thenReturn(
                MovieResponse.builder().id(1L).title("Inception").build());

        MovieResponse response = movieService.create(createRequest);

        assertThat(response.getTitle()).isEqualTo("Inception");
        verify(movieRepository).save(movie);
    }

    @Test
    void getById_shouldThrowNotFound_whenMovieMissing() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldRemoveMovie_whenExists() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        movieService.delete(1L);

        verify(movieRepository).delete(movie);
    }

    @Test
    void delete_shouldThrowNotFound_whenMovieMissing() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(movieRepository, never()).delete(any());
    }
}
