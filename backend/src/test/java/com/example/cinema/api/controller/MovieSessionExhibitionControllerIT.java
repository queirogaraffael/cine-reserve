package com.example.cinema.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.movie.AudioType;
import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.domain.movie.MovieFormat;
import com.example.cinema.api.domain.movie.MovieRating;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.repository.CinemaRepository;
import com.example.cinema.api.repository.GenreRepository;
import com.example.cinema.api.repository.MovieExhibitionRepository;
import com.example.cinema.api.repository.MovieRepository;
import com.example.cinema.api.repository.MovieSessionRepository;
import com.example.cinema.api.repository.RoomRepository;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.moviesession.CreateMovieSessionUseCase;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovieSessionExhibitionControllerIT {

    @Autowired private MockMvc mockMvc;

    @Autowired private MovieRepository movieRepositoryJpa;

    @Autowired private RoomRepository roomRepositoryJpa;

    @Autowired private MovieSessionRepository movieSessionRepositoryJpa;

    @Autowired private MovieExhibitionRepository movieExhibitionRepositoryJpa;

    @Autowired private CinemaRepository cinemaRepositoryJpa;

    @Autowired private GenreRepository genreRepositoryJpa;

    @Autowired private CreateMovieSessionUseCase createMovieSessionUseCase;

    private Long exhibitionId;
    private Long roomId;

    @BeforeEach
    void setup() {
        movieSessionRepositoryJpa.deleteAll();
        movieExhibitionRepositoryJpa.deleteAll();
        movieRepositoryJpa.deleteAll();
        roomRepositoryJpa.deleteAll();
        cinemaRepositoryJpa.deleteAll();
        genreRepositoryJpa.deleteAll();

        Genre genre = genreRepositoryJpa.save(new Genre("AÃ§Ã£o"));
        Cinema cinema =
                cinemaRepositoryJpa.save(new Cinema("Cinema Teste", "SÃ£o Paulo", "SP", null));
        Movie movie =
                movieRepositoryJpa.save(
                        new Movie(
                                "Inception",
                                "A dream within a dream.",
                                LocalDate.of(2010, 7, 16),
                                148,
                                "https://poster.url/inception.jpg",
                                genre,
                                MovieRating.A14,
                                false));

        Room room = roomRepositoryJpa.save(new Room("SALA 1", cinema));
        roomId = room.getId();

        MovieExhibition exhibition =
                movieExhibitionRepositoryJpa.save(
                        new MovieExhibition(movie, cinema, MovieFormat.F2D, AudioType.DUBLADO));
        exhibitionId = exhibition.getId();
    }

    @AfterEach
    void tearDown() {
        movieSessionRepositoryJpa.deleteAll();
        movieExhibitionRepositoryJpa.deleteAll();
        movieRepositoryJpa.deleteAll();
        roomRepositoryJpa.deleteAll();
        cinemaRepositoryJpa.deleteAll();
        genreRepositoryJpa.deleteAll();
    }

    private void createSession(LocalDate date, LocalTime start, LocalTime end) {
        MovieSessionRequestDTO dto = new MovieSessionRequestDTO();
        dto.setShowDate(date);
        dto.setStartTime(start);
        dto.setEndTime(end);
        dto.setBasePrice(new BigDecimal("25.00"));
        dto.setRoomId(roomId);
        dto.setExhibitionId(exhibitionId);
        AuthenticatedUser mockUser =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")),
                        null);
        createMovieSessionUseCase.execute(dto, mockUser);
    }

    @Test
    void shouldReturnSessionsGroupedByDayAndRoom() throws Exception {
        createSession(LocalDate.now().plusDays(1), LocalTime.of(18, 0), LocalTime.of(20, 30));

        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exhibitionId").value(exhibitionId))
                .andExpect(jsonPath("$.format").value("F2D"))
                .andExpect(jsonPath("$.audio").value("DUBLADO"))
                .andExpect(jsonPath("$.movieDetails.title").value("Inception"))
                .andExpect(jsonPath("$.movieDetails.description").value("A dream within a dream."))
                .andExpect(jsonPath("$.days").isArray())
                .andExpect(jsonPath("$.days[0].rooms[0].roomName").value("SALA 1"))
                .andExpect(jsonPath("$.days[0].rooms[0].sessions[0].status").value("AVAILABLE"));
    }

    @Test
    void shouldReturnUnavailableStatusForSessionWithinCutoffWindow() throws Exception {
        LocalTime start = LocalTime.now().plusMinutes(30);
        LocalTime end = start.plusMinutes(120);

        if (end.isBefore(start)) {
            end = LocalTime.MAX;
        }

        createSession(LocalDate.now(), start, end);

        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].rooms[0].sessions[0].status").value("UNAVAILABLE"));
    }

    @Test
    void shouldNotReturnCancelledSessions() throws Exception {
        createSession(LocalDate.now().plusDays(1), LocalTime.of(20, 0), LocalTime.of(22, 0));
        movieSessionRepositoryJpa
                .findAll()
                .forEach(
                        s -> {
                            s.setCanceled(true);
                            movieSessionRepositoryJpa.save(s);
                        });

        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").isEmpty());
    }

    @Test
    void shouldReturnEmptyDaysWhenNoSessionsExistForExhibition() throws Exception {
        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").isEmpty());
    }

    @Test
    void shouldReturn404WhenExhibitionDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldBeAccessibleWithoutJwtToken() throws Exception {
        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldPopulateMovieDetailsCorrectly() throws Exception {
        createSession(LocalDate.now().plusDays(2), LocalTime.of(15, 0), LocalTime.of(17, 0));

        mockMvc.perform(get("/api/exhibitions/{exhibitionId}/sessions", exhibitionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieDetails.description").value("A dream within a dream."))
                .andExpect(jsonPath("$.movieDetails.duration").value(148))
                .andExpect(jsonPath("$.movieDetails.rating").value("A14"))
                .andExpect(jsonPath("$.movieDetails.genre").value("AÃ§Ã£o"));
    }
}
