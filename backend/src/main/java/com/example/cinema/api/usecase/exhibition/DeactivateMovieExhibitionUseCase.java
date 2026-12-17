package com.example.cinema.api.usecase.exhibition;

import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.MovieExhibitionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeactivateMovieExhibitionUseCase {

    private final MovieExhibitionService movieExhibitionService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;

    public DeactivateMovieExhibitionUseCase(
            MovieExhibitionService movieExhibitionService,
            CinemaOwnershipValidator cinemaOwnershipValidator) {
        this.movieExhibitionService = movieExhibitionService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
    }

    @Transactional
    public void execute(Long exhibitionId, AuthenticatedUser user) {
        MovieExhibition exhibition = movieExhibitionService.findByIdWithCinemaOrThrow(exhibitionId);
        cinemaOwnershipValidator.validate(user, exhibition.getCinema().getId());
        exhibition.deactivate();
        movieExhibitionService.save(exhibition);
    }
}
