package com.example.cinema.api.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.cinema.api.domain.movie.AudioType;
import com.example.cinema.api.domain.movie.MovieFormat;
import com.example.cinema.api.dto.movie.MovieExhibitionRequestDTO;
import com.example.cinema.api.repository.CinemaRepository;
import com.example.cinema.api.repository.MovieExhibitionRepository;
import com.example.cinema.api.repository.MovieRepository;
import com.example.cinema.api.security.AuthenticatedUser;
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
class MovieExhibitionServiceTest {

    @Mock private MovieExhibitionRepository movieExhibitionRepositoryJpa;

    @Mock private MovieRepository movieRepositoryJpa;

    @Mock private CinemaRepository cinemaRepositoryJpa;

    @Mock private CinemaAdminService cinemaAdminService;

    @InjectMocks private MovieExhibitionService movieExhibitionService;

    @Test
    void createExhibition_asCinemaAdmin_wrongCinema_throwsAccessDenied() {
        AuthenticatedUser user =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        2L);
        MovieExhibitionRequestDTO request =
                new MovieExhibitionRequestDTO(1L, 1L, MovieFormat.F2D, AudioType.DUBLADO);

        org.mockito.Mockito.doThrow(
                        new AccessDeniedException(
                                "Você não tem permissão para acessar ou modificar este cinema."))
                .when(cinemaAdminService)
                .validateCinemaOwnership(user, 1L);

        assertThrows(
                AccessDeniedException.class,
                () -> movieExhibitionService.createExhibition(request, user));
    }
}
