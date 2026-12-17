package com.example.cinema.api.usecase.exhibition;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.dto.movie.MovieExhibitionCardDTO;
import com.example.cinema.api.dto.movie.MovieExhibitionRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.MovieExhibitionService;
import com.example.cinema.api.service.MovieService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateMovieExhibitionUseCase {

    private final MovieExhibitionService movieExhibitionService;
    private final MovieService movieService;
    private final CinemaService cinemaService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;

    public CreateMovieExhibitionUseCase(
            MovieExhibitionService movieExhibitionService,
            MovieService movieService,
            CinemaService cinemaService,
            CinemaOwnershipValidator cinemaOwnershipValidator) {
        this.movieExhibitionService = movieExhibitionService;
        this.movieService = movieService;
        this.cinemaService = cinemaService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
    }

    @Transactional
    public MovieExhibitionCardDTO execute(MovieExhibitionRequestDTO dto, AuthenticatedUser user) {
        cinemaOwnershipValidator.validate(user, dto.getCinemaId());

        Movie movie = movieService.findByIdOrThrow(dto.getMovieId());
        Cinema cinema = cinemaService.findByIdOrThrowWithId(dto.getCinemaId());

        MovieExhibition exhibition =
                new MovieExhibition(movie, cinema, dto.getFormat(), dto.getAudio());
        movieExhibitionService.save(exhibition);
        return new MovieExhibitionCardDTO(exhibition);
    }
}
