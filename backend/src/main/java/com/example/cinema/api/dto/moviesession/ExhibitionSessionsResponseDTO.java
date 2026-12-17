package com.example.cinema.api.dto.moviesession;

import com.example.cinema.api.domain.movie.AudioType;
import com.example.cinema.api.domain.movie.MovieFormat;
import com.example.cinema.api.dto.movie.MovieDetailsDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExhibitionSessionsResponseDTO {

    private Long exhibitionId;
    private MovieFormat format;
    private AudioType audio;
    private MovieDetailsDTO movieDetails;
    private List<DaySessionsDTO> days;
}
