package com.example.cinema.api.usecase.room;

import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.RoomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListRoomsUseCase {

    private final RoomService roomService;

    public ListRoomsUseCase(RoomService roomService) {
        this.roomService = roomService;
    }

    @Transactional(readOnly = true)
    public Page<RoomResponseDTO> execute(int page, int size, AuthenticatedUser user) {
        Pageable pageable = PageRequest.of(page, size);

        if (user.getCinemaId() != null) {
            return roomService.findAllByCinemaIdPaginado(user.getCinemaId(), pageable);
        }

        return roomService.findAllPaginado(pageable);
    }
}
