package com.example.cinema.api.service;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.genre.exception.GenreNotFoundException;
import com.example.cinema.api.repository.GenreRepository;
import com.example.cinema.api.repository.projection.GenreResponseDTOProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Transactional
    public Genre save(Genre genre) {
        return genreRepository.save(genre);
    }

    @Transactional(readOnly = true)
    public Genre findActiveByIdOrThrow(Long id) {
        return genreRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new GenreNotFoundException("Gênero não encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<GenreResponseDTOProjection> findAllActive(Pageable pageable) {
        return genreRepository.findAllByActiveTrue(pageable);
    }

    @Transactional(readOnly = true)
    public Page<GenreResponseDTOProjection> findActiveByName(String name, Pageable pageable) {
        return genreRepository.findByNameContainingIgnoreCaseAndActiveTrue(name, pageable);
    }

    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return genreRepository.existsByName(name);
    }

    @Transactional(readOnly = true)
    public boolean existsActiveById(Long id) {
        return genreRepository.existsByIdAndActiveTrue(id);
    }

    @Transactional
    public void softDelete(Long id) {
        genreRepository.softDelete(id);
    }
}
