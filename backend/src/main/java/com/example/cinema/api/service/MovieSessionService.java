package com.example.cinema.api.service;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.movie.exception.MovieSessionNotFoundException;
import com.example.cinema.api.repository.MovieSessionRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieSessionService {

    private final MovieSessionRepository movieSessionRepository;

    public MovieSessionService(MovieSessionRepository movieSessionRepository) {
        this.movieSessionRepository = movieSessionRepository;
    }

    @Transactional(readOnly = true)
    public boolean existsSessionConflict(
            Long roomId, LocalDate showDate, LocalTime startTime, LocalTime endTime) {
        return movieSessionRepository.existsSessionConflict(roomId, showDate, startTime, endTime);
    }

    @Transactional
    public MovieSession save(MovieSession movieSession) {
        return movieSessionRepository.save(movieSession);
    }

    @Transactional(readOnly = true)
    public MovieSession findByIdOrThrow(Long sessionId, String notFoundMessage) {
        return movieSessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new MovieSessionNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public List<Long> findUnavailableSeatIds(Long sessionId) {
        return movieSessionRepository.findUnavailableSeatIds(sessionId);
    }

    @Transactional(readOnly = true)
    public List<MovieSession> findSessionsByExhibitionAndDateRange(
            Long exhibitionId, LocalDate startDate, LocalDate endDate) {
        return movieSessionRepository.findSessionsByExhibitionAndDateRange(
                exhibitionId, startDate, endDate);
    }
}
