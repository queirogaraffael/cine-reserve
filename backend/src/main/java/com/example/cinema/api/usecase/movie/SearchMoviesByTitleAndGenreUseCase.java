package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.service.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SearchMoviesByTitleAndGenreUseCase {

    private final MovieService movieService;

    public SearchMoviesByTitleAndGenreUseCase(MovieService movieService) {
        this.movieService = movieService;
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> execute(String title, Long genreId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return movieService.findByTitleAndGenreId(title, genreId, pageable);
    }
}
