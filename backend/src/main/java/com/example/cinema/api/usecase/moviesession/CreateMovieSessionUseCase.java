package com.example.cinema.api.usecase.moviesession;

import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.movie.exception.InvalidMovieSessionTimeRangeException;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.exception.RoomScheduleConflictException;
import com.example.cinema.api.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.dto.moviesession.MovieSessionResponseDTO;
import com.example.cinema.api.mapper.SessionMapper;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.MovieExhibitionService;
import com.example.cinema.api.service.MovieSessionService;
import com.example.cinema.api.service.RoomService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateMovieSessionUseCase {

    private final MovieSessionService movieSessionService;
    private final MovieExhibitionService movieExhibitionService;
    private final RoomService roomService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;
    private final SessionMapper sessionMapper;

    public CreateMovieSessionUseCase(
            MovieSessionService movieSessionService,
            MovieExhibitionService movieExhibitionService,
            RoomService roomService,
            CinemaOwnershipValidator cinemaOwnershipValidator,
            SessionMapper sessionMapper) {
        this.movieSessionService = movieSessionService;
        this.movieExhibitionService = movieExhibitionService;
        this.roomService = roomService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
        this.sessionMapper = sessionMapper;
    }

    @Transactional
    public MovieSessionResponseDTO execute(MovieSessionRequestDTO dto, AuthenticatedUser user) {
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new InvalidMovieSessionTimeRangeException(
                    "A hora de início deve ser antes da hora de término.");
        }

        boolean conflict =
                movieSessionService.existsSessionConflict(
                        dto.getRoomId(), dto.getShowDate(), dto.getStartTime(), dto.getEndTime());

        if (conflict) {
            throw new RoomScheduleConflictException("A sala já está reservada para esse horário.");
        }

        MovieExhibition exhibition = movieExhibitionService.findByIdOrThrow(dto.getExhibitionId());

        cinemaOwnershipValidator.validate(user, exhibition.getCinema().getId());

        Room room =
                roomService.findByIdOrThrow(
                        dto.getRoomId(), "Sala: " + dto.getRoomId() + " não encontrada.");

        MovieSession movieSession =
                new MovieSession(
                        dto.getShowDate(),
                        dto.getStartTime(),
                        dto.getEndTime(),
                        dto.getBasePrice(),
                        room,
                        exhibition);

        movieSession = movieSessionService.save(movieSession);
        return sessionMapper.toResponseDTO(movieSession);
    }
}
