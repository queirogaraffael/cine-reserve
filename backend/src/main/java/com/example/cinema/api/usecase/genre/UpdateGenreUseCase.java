package com.example.cinema.api.usecase.genre;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.genre.exception.GenreAlreadyExistsException;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.dto.genre.GenreUpdateDTO;
import com.example.cinema.api.mapper.GenreMapper;
import com.example.cinema.api.service.GenreService;
import java.util.Objects;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateGenreUseCase {

    private final GenreService genreService;
    private final GenreMapper genreMapper;

    public UpdateGenreUseCase(GenreService genreService, GenreMapper genreMapper) {
        this.genreService = genreService;
        this.genreMapper = genreMapper;
    }

    @Transactional
    @CachePut(value = "genres", key = "#id")
    public GenreResponseDTO execute(Long id, GenreUpdateDTO dto) {
        Genre genre = genreService.findActiveByIdOrThrow(id);

        if (genreService.existsByName(dto.getName())
                && !Objects.equals(dto.getName(), genre.getName())) {
            throw new GenreAlreadyExistsException(
                    "Gênero com o nome " + dto.getName() + " já existe");
        }

        genreMapper.updateEntityFromDTO(dto, genre);
        return genreMapper.toDTO(genreService.save(genre));
    }
}
