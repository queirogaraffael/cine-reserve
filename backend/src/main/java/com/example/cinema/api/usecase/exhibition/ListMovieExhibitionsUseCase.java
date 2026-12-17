package com.example.cinema.api.usecase.exhibition;

import com.example.cinema.api.domain.cinema.exception.CinemaNotFoundException;
import com.example.cinema.api.dto.movie.MovieExhibitionCardDTO;
import com.example.cinema.api.dto.movie.MovieListingFilterDTO;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.MovieExhibitionService;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListMovieExhibitionsUseCase {

    private final CinemaService cinemaService;
    private final MovieExhibitionService movieExhibitionService;

    public ListMovieExhibitionsUseCase(
            CinemaService cinemaService, MovieExhibitionService movieExhibitionService) {
        this.cinemaService = cinemaService;
        this.movieExhibitionService = movieExhibitionService;
    }

    @Transactional(readOnly = true)
    public List<MovieExhibitionCardDTO> execute(Long cinemaId, MovieListingFilterDTO filter) {
        if (!cinemaService.existsById(cinemaId)) {
            throw new CinemaNotFoundException("Cinema " + cinemaId + " não encontrado.");
        }
        return movieExhibitionService.findAllByFilters(cinemaId, filter).stream()
                .map(MovieExhibitionCardDTO::new)
                .toList();
    }
}
