package com.example.cinema.api.usecase.genre;

import com.example.cinema.api.domain.genre.exception.GenreNotFoundException;
import com.example.cinema.api.service.GenreService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeleteGenreUseCase {

    private final GenreService genreService;

    public DeleteGenreUseCase(GenreService genreService) {
        this.genreService = genreService;
    }

    @Transactional
    @CacheEvict(value = "genres", key = "#id")
    public void execute(Long id) {
        if (!genreService.existsActiveById(id)) {
            throw new GenreNotFoundException("Gênero não encontrado");
        }
        genreService.softDelete(id);
    }
}
