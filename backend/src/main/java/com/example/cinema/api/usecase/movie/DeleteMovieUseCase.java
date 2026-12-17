package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.domain.movie.exception.MovieNotFoundException;
import com.example.cinema.api.service.MovieService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeleteMovieUseCase {

    private final MovieService movieService;

    public DeleteMovieUseCase(MovieService movieService) {
        this.movieService = movieService;
    }

    @Transactional
    @CacheEvict(value = "movies", key = "#id")
    public void execute(Long id) {
        if (!movieService.existsActiveById(id)) {
            throw new MovieNotFoundException("Filme não encontrado");
        }
        movieService.softDelete(id);
    }
}
