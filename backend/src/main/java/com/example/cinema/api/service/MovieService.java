package com.example.cinema.api.service;

import com.example.cinema.api.domain.movie.Movie;
import com.example.cinema.api.domain.movie.exception.MovieNotFoundException;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.repository.MovieRepository;
import com.example.cinema.api.repository.projection.MovieResponseDTOProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional
    public Movie save(Movie movie) {
        return movieRepository.save(movie);
    }

    @Transactional(readOnly = true)
    public Movie findByIdOrThrow(Long id) {
        return movieRepository
                .findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Filme " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public Movie findActiveByIdOrThrow(Long id) {
        return movieRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new MovieNotFoundException("Filme não encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> findAllPaginado(Pageable pageable) {
        return movieRepository.findAllPaginado(pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> findAvailableMovies(Pageable pageable) {
        return movieRepository.findAvailableMovies(pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> findByGenreId(Long genreId, Pageable pageable) {
        return movieRepository.findByGenreId(genreId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTO> findByTitleAndGenreId(
            String title, Long genreId, Pageable pageable) {
        return movieRepository.findByTitleContainingAndGenreId(title, genreId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovieResponseDTOProjection> findActiveByTitle(String title, Pageable pageable) {
        return movieRepository.findByTitleContainingIgnoreCaseAndActiveTrue(title, pageable);
    }

    @Transactional(readOnly = true)
    public boolean existsActiveById(Long id) {
        return movieRepository.existsByIdAndActiveTrue(id);
    }

    @Transactional
    public void softDelete(Long id) {
        movieRepository.softDelete(id);
    }
}
