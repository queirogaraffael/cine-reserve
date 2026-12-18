package com.example.cinema.api.service;

import com.example.cinema.api.domain.room.Seat;
import com.example.cinema.api.repository.SeatRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @Transactional(readOnly = true)
    public List<Seat> findActiveByRoomId(Long roomId) {
        return seatRepository.findByRoomIdAndActiveTrue(roomId);
    }

    @Transactional(readOnly = true)
    public List<Seat> findAllById(Iterable<Long> ids) {
        return seatRepository.findAllById(ids);
    }

    @Transactional(readOnly = true)
    public Optional<Seat> findById(Long id) {
        return seatRepository.findById(id);
    }
}
