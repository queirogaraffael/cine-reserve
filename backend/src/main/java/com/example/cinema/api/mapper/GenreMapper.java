package com.example.cinema.api.mapper;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.dto.genre.GenreUpdateDTO;
import com.example.cinema.api.repository.projection.GenreResponseDTOProjection;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GenreMapper {
    GenreResponseDTO toDTO(Genre genre);

    void updateEntityFromDTO(GenreUpdateDTO dto, @MappingTarget Genre genre);

    GenreResponseDTO toDTO(GenreResponseDTOProjection projection);
}
