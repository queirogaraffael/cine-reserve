package com.example.cinema.api.usecase.room;

import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.exception.RoomNameAlreadyExistsInCinemaException;
import com.example.cinema.api.dto.room.RoomRequestDTO;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.mapper.RoomMapper;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.RoomService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateRoomUseCase {

    private final RoomService roomService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;
    private final RoomMapper roomMapper;

    public UpdateRoomUseCase(
            RoomService roomService,
            CinemaOwnershipValidator cinemaOwnershipValidator,
            RoomMapper roomMapper) {
        this.roomService = roomService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
        this.roomMapper = roomMapper;
    }

    @Transactional
    @CachePut(value = "rooms", key = "#id")
    public RoomResponseDTO execute(Long id, RoomRequestDTO roomRequestDTO, AuthenticatedUser user) {
        Room room = roomService.findActiveByIdOrThrow(id, "Sala não encontrada para modificação");

        cinemaOwnershipValidator.validate(user, room.getCinema().getId());
        cinemaOwnershipValidator.validate(user, roomRequestDTO.getCinemaId());

        if (roomService.existsByNameAndCinemaId(roomRequestDTO.getName(), room.getCinema().getId())
                && !room.getName().equals(roomRequestDTO.getName())) {
            throw new RoomNameAlreadyExistsInCinemaException(
                    "Nome de sala já cadastrado neste cinema.");
        }

        room.changeName(roomRequestDTO.getName());
        return roomMapper.toDTO(roomService.save(room));
    }
}
