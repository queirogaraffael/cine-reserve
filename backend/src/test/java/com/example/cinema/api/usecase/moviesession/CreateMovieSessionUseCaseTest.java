package com.example.cinema.api.usecase.moviesession;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.mapper.SessionMapper;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.MovieExhibitionService;
import com.example.cinema.api.service.MovieSessionService;
import com.example.cinema.api.service.RoomService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CreateMovieSessionUseCaseTest {

    @Mock private MovieSessionService movieSessionService;
    @Mock private MovieExhibitionService movieExhibitionService;
    @Mock private RoomService roomService;
    @Mock private CinemaOwnershipValidator cinemaOwnershipValidator;
    @Mock private SessionMapper sessionMapper;

    @InjectMocks private CreateMovieSessionUseCase createMovieSessionUseCase;

    @Test
    void createSession_asCinemaAdmin_wrongCinema_throwsAccessDenied() {
        AuthenticatedUser user =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        2L);
        MovieSessionRequestDTO request =
                new MovieSessionRequestDTO(
                        LocalDate.now(),
                        LocalTime.of(10, 0),
                        LocalTime.of(12, 0),
                        BigDecimal.TEN,
                        1L,
                        1L);

        Cinema cinema = new Cinema();
        ReflectionTestUtils.setField(cinema, "id", 1L);
        MovieExhibition exhibition = new MovieExhibition();
        ReflectionTestUtils.setField(exhibition, "cinema", cinema);

        when(movieSessionService.existsSessionConflict(any(), any(), any(), any()))
                .thenReturn(false);
        when(movieExhibitionService.findByIdOrThrow(1L)).thenReturn(exhibition);

        doThrow(
                        new AccessDeniedException(
                                "Você não tem permissão para acessar ou modificar este cinema."))
                .when(cinemaOwnershipValidator)
                .validate(user, 1L);

        assertThrows(
                AccessDeniedException.class,
                () -> createMovieSessionUseCase.execute(request, user));
    }
}
