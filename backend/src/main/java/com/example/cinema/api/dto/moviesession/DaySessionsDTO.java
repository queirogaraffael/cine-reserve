package com.example.cinema.api.dto.moviesession;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DaySessionsDTO {

    private LocalDate date;
    private String dayOfWeek;
    private List<RoomSessionsDTO> rooms;
}
