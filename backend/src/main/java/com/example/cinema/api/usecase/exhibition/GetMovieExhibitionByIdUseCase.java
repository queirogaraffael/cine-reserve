package com.example.cinema.api.usecase.exhibition;

import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.dto.movie.MovieExhibitionCardDTO;
import com.example.cinema.api.service.MovieExhibitionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetMovieExhibitionByIdUseCase {

    private final MovieExhibitionService movieExhibitionService;

    public GetMovieExhibitionByIdUseCase(MovieExhibitionService movieExhibitionService) {
        this.movieExhibitionService = movieExhibitionService;
    }

    @Transactional
    public MovieExhibitionCardDTO execute(Long exhibitionId) {
        MovieExhibition exhibition = movieExhibitionService.findByIdOrThrow(exhibitionId);
        return new MovieExhibitionCardDTO(exhibition);
    }
}
