package com.example.cinema.api.service;

import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.exception.RoomNotFoundException;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Room save(Room room) {
        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public Room findByIdOrThrow(Long id, String notFoundMessage) {
        return roomRepository
                .findById(id)
                .orElseThrow(() -> new RoomNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public Room findActiveByIdOrThrow(Long id, String notFoundMessage) {
        return roomRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RoomNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public boolean existsByNameAndCinemaId(String name, Long cinemaId) {
        return roomRepository.existsByNameAndCinemaId(name, cinemaId);
    }

    @Transactional(readOnly = true)
    public Page<RoomResponseDTO> findAllByCinemaIdPaginado(Long cinemaId, Pageable pageable) {
        return roomRepository.findAllByCinemaIdPaginado(cinemaId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<RoomResponseDTO> findAllPaginado(Pageable pageable) {
        return roomRepository.findAllPaginado(pageable);
    }

    @Transactional
    public void softDelete(Long id) {
        roomRepository.softDelete(id);
    }
}
