package com.example.cinema.api.usecase.room;

import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.mapper.RoomMapper;
import com.example.cinema.api.service.RoomService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetRoomByIdUseCase {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public GetRoomByIdUseCase(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @Transactional(readOnly = true)
    @CachePut(value = "rooms", key = "#id")
    public RoomResponseDTO execute(Long id) {
        Room room = roomService.findActiveByIdOrThrow(id, "Sala não encontrada");
        return roomMapper.toDTO(room);
    }
}
