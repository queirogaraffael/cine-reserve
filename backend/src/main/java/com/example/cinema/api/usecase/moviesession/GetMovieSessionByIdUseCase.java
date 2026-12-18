package com.example.cinema.api.usecase.moviesession;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.dto.moviesession.MovieSessionResponseDTO;
import com.example.cinema.api.mapper.SessionMapper;
import com.example.cinema.api.service.MovieSessionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetMovieSessionByIdUseCase {

    private final MovieSessionService movieSessionService;
    private final SessionMapper sessionMapper;

    public GetMovieSessionByIdUseCase(
            MovieSessionService movieSessionService, SessionMapper sessionMapper) {
        this.movieSessionService = movieSessionService;
        this.sessionMapper = sessionMapper;
    }

    @Transactional(readOnly = true)
    public MovieSessionResponseDTO execute(Long movieSessionId) {
        MovieSession movieSession =
                movieSessionService.findByIdOrThrow(
                        movieSessionId, "Sessão " + movieSessionId + " não encontrada.");
        return sessionMapper.toResponseDTO(movieSession);
    }
}
