package com.example.cinema.api.usecase.genre;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.mapper.GenreMapper;
import com.example.cinema.api.service.GenreService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetGenreByIdUseCase {

    private final GenreService genreService;
    private final GenreMapper genreMapper;

    public GetGenreByIdUseCase(GenreService genreService, GenreMapper genreMapper) {
        this.genreService = genreService;
        this.genreMapper = genreMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "genres", key = "#id")
    public GenreResponseDTO execute(Long id) {
        Genre genre = genreService.findActiveByIdOrThrow(id);
        return genreMapper.toDTO(genre);
    }
}
