package com.example.cinema.api.usecase.room;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.exception.RoomNameAlreadyExistsInCinemaException;
import com.example.cinema.api.dto.room.RoomRequestDTO;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.mapper.RoomMapper;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.RoomService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateRoomUseCase {

    private final RoomService roomService;
    private final CinemaService cinemaService;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;
    private final RoomMapper roomMapper;

    public CreateRoomUseCase(
            RoomService roomService,
            CinemaService cinemaService,
            CinemaOwnershipValidator cinemaOwnershipValidator,
            RoomMapper roomMapper) {
        this.roomService = roomService;
        this.cinemaService = cinemaService;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
        this.roomMapper = roomMapper;
    }

    @Transactional
    @CachePut(value = "rooms", key = "#result.id")
    public RoomResponseDTO execute(RoomRequestDTO roomRequestDTO, AuthenticatedUser user) {
        cinemaOwnershipValidator.validate(user, roomRequestDTO.getCinemaId());

        Cinema cinema = cinemaService.findByIdOrThrowRequired(roomRequestDTO.getCinemaId());

        if (roomService.existsByNameAndCinemaId(
                roomRequestDTO.getName(), roomRequestDTO.getCinemaId())) {
            throw new RoomNameAlreadyExistsInCinemaException(
                    "Nome de sala já cadastrado neste cinema.");
        }

        Room room = new Room(roomRequestDTO.getName(), cinema);
        return roomMapper.toDTO(roomService.save(room));
    }
}
