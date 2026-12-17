package com.example.cinema.api.usecase.genre;

import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.mapper.GenreMapper;
import com.example.cinema.api.service.GenreService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SearchGenresByNameUseCase {

    private final GenreService genreService;
    private final GenreMapper genreMapper;

    public SearchGenresByNameUseCase(GenreService genreService, GenreMapper genreMapper) {
        this.genreService = genreService;
        this.genreMapper = genreMapper;
    }

    @Transactional(readOnly = true)
    public Page<GenreResponseDTO> execute(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return genreService.findActiveByName(name, pageable).map(genreMapper::toDTO);
    }
}
