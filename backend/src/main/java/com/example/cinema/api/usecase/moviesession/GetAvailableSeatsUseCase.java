package com.example.cinema.api.usecase.moviesession;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.Seat;
import com.example.cinema.api.dto.seat.SeatDTO;
import com.example.cinema.api.service.MovieSessionService;
import com.example.cinema.api.service.SeatService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetAvailableSeatsUseCase {

    private final MovieSessionService movieSessionService;
    private final SeatService seatService;

    public GetAvailableSeatsUseCase(
            MovieSessionService movieSessionService, SeatService seatService) {
        this.movieSessionService = movieSessionService;
        this.seatService = seatService;
    }

    @Transactional(readOnly = true)
    public List<SeatDTO> execute(Long sessionId) {
        MovieSession movieSession =
                movieSessionService.findByIdOrThrow(
                        sessionId, "Sessão " + sessionId + " não encontrada.");

        Room room = movieSession.getCinemaRoom();

        List<Seat> allSeats = seatService.findActiveByRoomId(room.getId());
        List<Long> unavailableSeatIds = movieSessionService.findUnavailableSeatIds(sessionId);
        Set<Long> unavailableSet = new HashSet<>(unavailableSeatIds);

        return allSeats.stream()
                .map(
                        seat ->
                                new SeatDTO(
                                        seat.getId(),
                                        seat.getCode(),
                                        seat.getRowLetter(),
                                        seat.getColumnNumber(),
                                        seat.getType().name(),
                                        !unavailableSet.contains(seat.getId())))
                .toList();
    }
}
