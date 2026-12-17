package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.mapper.MovieMapper;
import com.example.cinema.api.service.MovieService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetMovieByIdUseCase {

    private final MovieService movieService;
    private final MovieMapper movieMapper;

    public GetMovieByIdUseCase(MovieService movieService, MovieMapper movieMapper) {
        this.movieService = movieService;
        this.movieMapper = movieMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "movies", key = "#id")
    public MovieResponseDTO execute(Long id) {
        Movie movie = movieService.findActiveByIdOrThrow(id);
        return movieMapper.toDTO(movie);
    }
}
