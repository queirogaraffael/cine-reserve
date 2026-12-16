package com.example.cinema.api.application.dto.moviesession;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RoomSessionsDTO {

    private Long roomId;
    private String roomName;
    private List<SessionSlotDTO> sessions;
}
