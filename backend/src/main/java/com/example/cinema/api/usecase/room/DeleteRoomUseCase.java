package com.example.cinema.api.usecase.room;

import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.RoomService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeleteRoomUseCase {

    private final RoomService roomService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;

    public DeleteRoomUseCase(
            RoomService roomService, CinemaOwnershipValidator cinemaOwnershipValidator) {
        this.roomService = roomService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
    }

    @Transactional
    @CacheEvict(value = "rooms", key = "#id")
    public void execute(Long id, AuthenticatedUser user) {
        Room room = roomService.findActiveByIdOrThrow(id, "Sala não encontrada");
        cinemaOwnershipValidator.validate(user, room.getCinema().getId());
        roomService.softDelete(id);
    }
}
