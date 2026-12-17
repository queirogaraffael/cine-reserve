package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.dto.movie.MovieUpdateDTO;
import com.example.cinema.api.mapper.MovieMapper;
import com.example.cinema.api.service.GenreService;
import com.example.cinema.api.service.MovieService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateMovieUseCase {

    private final MovieService movieService;
    private final GenreService genreService;
    private final MovieMapper movieMapper;

    public UpdateMovieUseCase(
            MovieService movieService, GenreService genreService, MovieMapper movieMapper) {
        this.movieService = movieService;
        this.genreService = genreService;
        this.movieMapper = movieMapper;
    }

    @Transactional
    @CachePut(value = "movies", key = "#idMovie")
    public MovieResponseDTO execute(Long idMovie, MovieUpdateDTO dto) {
        Movie movie = movieService.findActiveByIdOrThrow(idMovie);
        Genre genre = genreService.findActiveByIdOrThrow(dto.getGenreId());

        movie.setGenre(genre);

        if (dto.getRating() != null) {
            movie.setRating(dto.getRating());
        }
        if (dto.getInTheaters() != null) {
            if (dto.getInTheaters()) {
                movie.putInTheaters();
            } else {
                movie.takeOffTheaters();
            }
        }
        if (dto.getPreRelease() != null) {
            movie.setPreReleaseStatus(dto.getPreRelease());
        }

        movieMapper.updateEntityFromDTO(dto, movie);
        Movie movieUpdated = movieService.save(movie);

        return movieMapper.toDTO(movieUpdated);
    }
}
