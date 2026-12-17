package com.example.cinema.api.service;

import com.example.cinema.api.domain.movie.MovieExhibition;
import com.example.cinema.api.domain.movie.exception.MovieExhibitionNotFoundException;
import com.example.cinema.api.dto.movie.MovieListingFilterDTO;
import com.example.cinema.api.repository.MovieExhibitionRepository;
import com.example.cinema.api.repository.specification.MovieExhibitionSpecification;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieExhibitionService {

    private final MovieExhibitionRepository movieExhibitionRepository;

    public MovieExhibitionService(MovieExhibitionRepository movieExhibitionRepository) {
        this.movieExhibitionRepository = movieExhibitionRepository;
    }

    @Transactional(readOnly = true)
    public List<MovieExhibition> findAllByFilters(Long cinemaId, MovieListingFilterDTO filter) {
        return movieExhibitionRepository.findAll(
                MovieExhibitionSpecification.withFilters(cinemaId, filter));
    }

    @Transactional
    public MovieExhibition save(MovieExhibition exhibition) {
        return movieExhibitionRepository.save(exhibition);
    }

    @Transactional(readOnly = true)
    public MovieExhibition findByIdOrThrow(Long exhibitionId) {
        return movieExhibitionRepository
                .findById(exhibitionId)
                .orElseThrow(
                        () ->
                                new MovieExhibitionNotFoundException(
                                        "Exibição " + exhibitionId + " não encontrada."));
    }

    @Transactional(readOnly = true)
    public MovieExhibition findByIdWithCinemaOrThrow(Long exhibitionId) {
        return movieExhibitionRepository
                .findByIdWithCinema(exhibitionId)
                .orElseThrow(
                        () ->
                                new MovieExhibitionNotFoundException(
                                        "Exibição " + exhibitionId + " não encontrada."));
    }
}
