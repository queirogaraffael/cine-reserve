package com.example.cinema.api.usecase.exhibition;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;

import com.example.cinema.api.domain.movie.AudioType;
import com.example.cinema.api.domain.movie.MovieFormat;
import com.example.cinema.api.dto.movie.MovieExhibitionRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.MovieExhibitionService;
import com.example.cinema.api.service.MovieService;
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

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CreateMovieExhibitionUseCaseTest {

    @Mock private MovieExhibitionService movieExhibitionService;
    @Mock private MovieService movieService;
    @Mock private CinemaService cinemaService;
    @Mock private CinemaOwnershipValidator cinemaOwnershipValidator;

    @InjectMocks private CreateMovieExhibitionUseCase createMovieExhibitionUseCase;

    @Test
    void createExhibition_asCinemaAdmin_wrongCinema_throwsAccessDenied() {
        AuthenticatedUser user =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        2L);
        MovieExhibitionRequestDTO request =
                new MovieExhibitionRequestDTO(1L, 1L, MovieFormat.F2D, AudioType.DUBLADO);

        doThrow(
                        new AccessDeniedException(
                                "Você não tem permissão para acessar ou modificar este cinema."))
                .when(cinemaOwnershipValidator)
                .validate(user, 1L);

        assertThrows(
                AccessDeniedException.class,
                () -> createMovieExhibitionUseCase.execute(request, user));
    }
}
