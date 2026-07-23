package com.bookmyshow.screens.service;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.Screen;
import com.bookmyshow.screens.entity.ScreenType;
import com.bookmyshow.screens.exception.DuplicateResourceException;
import com.bookmyshow.screens.exception.ResourceNotFoundException;
import com.bookmyshow.screens.mapper.ScreenMapper;
import com.bookmyshow.screens.repository.ScreenRepository;
import com.bookmyshow.screens.service.impl.ScreenServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScreenServiceImplTest {

    @Mock
    private ScreenRepository screenRepository;

    @Mock
    private ScreenMapper screenMapper;

    @InjectMocks
    private ScreenServiceImpl screenService;

    private Screen screen;
    private CreateScreenRequest createRequest;

    @BeforeEach
    void setUp() {
        screen = Screen.builder()
                .id(1L)
                .name("Screen 1")
                .theatreName("PVR Forum Mall")
                .city("Bengaluru")
                .totalSeats(180)
                .screenType(ScreenType.IMAX)
                .build();

        createRequest = new CreateScreenRequest();
        createRequest.setName("Screen 1");
        createRequest.setTheatreName("PVR Forum Mall");
        createRequest.setCity("Bengaluru");
        createRequest.setTotalSeats(180);
        createRequest.setScreenType(ScreenType.IMAX);
    }

    @Test
    void create_shouldSaveAndReturnScreen() {
        when(screenRepository.existsByTheatreNameIgnoreCaseAndNameIgnoreCase("PVR Forum Mall", "Screen 1"))
                .thenReturn(false);
        when(screenMapper.toEntity(createRequest)).thenReturn(screen);
        when(screenRepository.save(screen)).thenReturn(screen);
        when(screenMapper.toResponse(screen)).thenReturn(
                ScreenResponse.builder().id(1L).name("Screen 1").build());

        ScreenResponse response = screenService.create(createRequest);

        assertThat(response.getName()).isEqualTo("Screen 1");
        verify(screenRepository).save(screen);
    }

    @Test
    void create_shouldThrowDuplicate_whenScreenAlreadyExistsForTheatre() {
        when(screenRepository.existsByTheatreNameIgnoreCaseAndNameIgnoreCase("PVR Forum Mall", "Screen 1"))
                .thenReturn(true);

        assertThatThrownBy(() -> screenService.create(createRequest))
                .isInstanceOf(DuplicateResourceException.class);

        verify(screenRepository, never()).save(any());
    }

    @Test
    void getById_shouldThrowNotFound_whenScreenMissing() {
        when(screenRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> screenService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldRemoveScreen_whenExists() {
        when(screenRepository.findById(1L)).thenReturn(Optional.of(screen));

        screenService.delete(1L);

        verify(screenRepository).delete(screen);
    }

    @Test
    void delete_shouldThrowNotFound_whenScreenMissing() {
        when(screenRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> screenService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(screenRepository, never()).delete(any());
    }
}
