package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.mapper.MovieMapper;
import com.example.cinema.api.service.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SearchMoviesByTitleUseCase {

    private final MovieService movieService;
    private final MovieMapper movieMapper;

    public SearchMoviesByTitleUseCase(MovieService movieService, MovieMapper movieMapper) {
        this.movieService = movieService;
        this.movieMapper = movieMapper;
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> execute(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return movieService.findActiveByTitle(title, pageable).map(movieMapper::projectionToDTO);
    }
}
