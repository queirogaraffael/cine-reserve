package com.example.cinema.api.usecase.genre;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.dto.genre.GenreRequestDTO;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.mapper.GenreMapper;
import com.example.cinema.api.service.GenreService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateGenreUseCase {

    private final GenreService genreService;
    private final GenreMapper genreMapper;

    public CreateGenreUseCase(GenreService genreService, GenreMapper genreMapper) {
        this.genreService = genreService;
        this.genreMapper = genreMapper;
    }

    @Transactional
    @CachePut(value = "genres", key = "#result.id")
    public GenreResponseDTO execute(GenreRequestDTO dto) {
        Genre genre = new Genre(dto.getName());
        return genreMapper.toDTO(genreService.save(genre));
    }
}
