package com.example.cinema.api.usecase.moviesession;

import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.dto.movie.MovieDetailsDTO;
import com.example.cinema.api.dto.moviesession.DaySessionsDTO;
import com.example.cinema.api.dto.moviesession.ExhibitionSessionsResponseDTO;
import com.example.cinema.api.dto.moviesession.RoomSessionsDTO;
import com.example.cinema.api.dto.moviesession.SessionSlotDTO;
import com.example.cinema.api.service.MovieExhibitionService;
import com.example.cinema.api.service.MovieSessionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetExhibitionSessionsUseCase {

    @Value("${cinema.session.availability-cutoff-minutes:60}")
    private int cutoffMinutes;

    private final MovieExhibitionService movieExhibitionService;
    private final MovieSessionService movieSessionService;

    public GetExhibitionSessionsUseCase(
            MovieExhibitionService movieExhibitionService,
            MovieSessionService movieSessionService) {
        this.movieExhibitionService = movieExhibitionService;
        this.movieSessionService = movieSessionService;
    }

    @Transactional(readOnly = true)
    public ExhibitionSessionsResponseDTO execute(Long exhibitionId) {
        MovieExhibition exhibition = movieExhibitionService.findByIdOrThrow(exhibitionId);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(6);
        LocalDateTime cutoff = LocalDateTime.now().plusMinutes(cutoffMinutes);

        List<MovieSession> sessions =
                movieSessionService.findSessionsByExhibitionAndDateRange(
                        exhibitionId, startDate, endDate);

        Map<LocalDate, Map<Room, List<MovieSession>>> grouped =
                sessions.stream()
                        .collect(
                                Collectors.groupingBy(
                                        MovieSession::getShowDate,
                                        Collectors.groupingBy(MovieSession::getCinemaRoom)));

        List<DaySessionsDTO> days =
                grouped.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .map(
                                dayEntry -> {
                                    List<RoomSessionsDTO> rooms =
                                            dayEntry.getValue().entrySet().stream()
                                                    .sorted(
                                                            Comparator.comparing(
                                                                    e -> e.getKey().getName()))
                                                    .map(
                                                            roomEntry ->
                                                                    toRoomSessions(
                                                                            roomEntry.getKey(),
                                                                            roomEntry.getValue(),
                                                                            cutoff))
                                                    .toList();
                                    String dayOfWeek =
                                            dayEntry.getKey()
                                                    .getDayOfWeek()
                                                    .getDisplayName(
                                                            TextStyle.FULL, new Locale("pt", "BR"))
                                                    .toUpperCase();
                                    return new DaySessionsDTO(dayEntry.getKey(), dayOfWeek, rooms);
                                })
                        .toList();

        return new ExhibitionSessionsResponseDTO(
                exhibition.getId(),
                exhibition.getFormat(),
                exhibition.getAudio(),
                new MovieDetailsDTO(exhibition.getMovie()),
                days);
    }

    private RoomSessionsDTO toRoomSessions(
            Room room, List<MovieSession> sessions, LocalDateTime cutoff) {
        List<SessionSlotDTO> slots =
                sessions.stream()
                        .sorted(Comparator.comparing(MovieSession::getStartTime))
                        .map(s -> toSessionSlot(s, cutoff))
                        .toList();
        return new RoomSessionsDTO(room.getId(), room.getName(), slots);
    }

    private SessionSlotDTO toSessionSlot(MovieSession session, LocalDateTime cutoff) {
        LocalDateTime sessionStart =
                LocalDateTime.of(session.getShowDate(), session.getStartTime());
        String status = sessionStart.isAfter(cutoff) ? "AVAILABLE" : "UNAVAILABLE";
        return new SessionSlotDTO(session.getId(), session.getStartTime(), status);
    }
}
