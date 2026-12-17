package com.example.cinema.api.usecase.movie;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.dto.movie.MovieRequestDTO;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.mapper.MovieMapper;
import com.example.cinema.api.service.GenreService;
import com.example.cinema.api.service.MovieService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateMovieUseCase {

    private final MovieService movieService;
    private final GenreService genreService;
    private final MovieMapper movieMapper;

    public CreateMovieUseCase(
            MovieService movieService, GenreService genreService, MovieMapper movieMapper) {
        this.movieService = movieService;
        this.genreService = genreService;
        this.movieMapper = movieMapper;
    }

    @Transactional
    @CachePut(value = "movies", key = "#result.id")
    public MovieResponseDTO execute(MovieRequestDTO dto) {
        Genre genre = genreService.findActiveByIdOrThrow(dto.getGenreId());

        Movie movie =
                new Movie(
                        dto.getTitle(),
                        dto.getDescription(),
                        dto.getReleaseDate(),
                        dto.getDuration(),
                        dto.getImageUrl(),
                        genre,
                        dto.getRating(),
                        dto.isPreRelease());

        return movieMapper.toDTO(movieService.save(movie));
    }
}
