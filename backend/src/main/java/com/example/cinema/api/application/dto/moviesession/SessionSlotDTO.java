package com.example.cinema.api.application.dto.moviesession;

import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SessionSlotDTO {

    private Long sessionId;
    private LocalTime startTime;
    private String status;
}
