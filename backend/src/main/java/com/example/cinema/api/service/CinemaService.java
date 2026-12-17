package com.example.cinema.api.service;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.cinema.exception.CinemaNotFoundException;
import com.example.cinema.api.domain.cinema.exception.CinemaRequiredException;
import com.example.cinema.api.repository.CinemaRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CinemaService {

    private final CinemaRepository cinemaRepository;

    public CinemaService(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    @Transactional(readOnly = true)
    public Cinema findByIdOrThrow(Long cinemaId) {
        return cinemaRepository
                .findById(cinemaId)
                .orElseThrow(() -> new CinemaNotFoundException("Cinema não encontrado"));
    }

    @Transactional(readOnly = true)
    public Cinema findByIdOrThrowWithId(Long cinemaId) {
        return cinemaRepository
                .findById(cinemaId)
                .orElseThrow(
                        () ->
                                new CinemaNotFoundException(
                                        "Cinema " + cinemaId + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public Cinema findByIdOrThrowRequired(Long cinemaId) {
        return cinemaRepository
                .findById(cinemaId)
                .orElseThrow(
                        () ->
                                new CinemaRequiredException(
                                        "Cinema não encontrado com id: " + cinemaId));
    }

    @Transactional(readOnly = true)
    public Optional<Cinema> findById(Long cinemaId) {
        return cinemaRepository.findById(cinemaId);
    }

    @Transactional(readOnly = true)
    public boolean existsById(Long cinemaId) {
        return cinemaRepository.existsById(cinemaId);
    }
}
