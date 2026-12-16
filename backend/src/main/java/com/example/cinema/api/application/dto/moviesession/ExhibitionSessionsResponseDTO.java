package com.example.cinema.api.application.dto.moviesession;

import com.example.cinema.api.application.dto.movie.MovieDetailsDTO;
import com.example.cinema.api.domain.movie.AudioType;
import com.example.cinema.api.domain.movie.MovieFormat;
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
