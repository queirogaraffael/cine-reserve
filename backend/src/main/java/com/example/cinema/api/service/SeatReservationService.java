package com.example.cinema.api.service;

import com.example.cinema.api.domain.seatreservation.SeatReservation;
import com.example.cinema.api.repository.SeatReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatReservationService {

    private final SeatReservationRepository seatReservationRepository;

    public SeatReservationService(SeatReservationRepository seatReservationRepository) {
        this.seatReservationRepository = seatReservationRepository;
    }

    @Transactional(readOnly = true)
    public List<SeatReservation> findAllByOrderIdIn(List<Long> orderIds) {
        return seatReservationRepository.findAllByOrderIdIn(orderIds);
    }

    @Transactional(readOnly = true)
    public List<SeatReservation> findActiveReservationsBySeatIdsAndSession(
            List<Long> seatIds, Long sessionId) {
        return seatReservationRepository.findActiveReservationsBySeatIdsAndSession(
                seatIds, sessionId);
    }

    @Transactional
    public SeatReservation save(SeatReservation reservation) {
        return seatReservationRepository.save(reservation);
    }

    @Transactional
    public void expireOldReservations(LocalDateTime now) {
        seatReservationRepository.expireOldReservations(now);
    }
}
