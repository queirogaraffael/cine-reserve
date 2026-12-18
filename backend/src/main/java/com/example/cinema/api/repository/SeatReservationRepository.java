package com.example.cinema.api.repository;

import com.example.cinema.api.domain.seatreservation.SeatReservation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatReservationRepository extends JpaRepository<SeatReservation, Long> {

    @Modifying
    @Query(
            """
      UPDATE SeatReservation r
      SET r.status = 'EXPIRED'
      WHERE r.status = 'RESERVED'
        AND r.expiresAt < :now
      """)
    void expireOldReservations(LocalDateTime now);

    @Query("SELECT r FROM SeatReservation r JOIN FETCH r.seat WHERE r.order.id IN :orderIds")
    List<SeatReservation> findAllByOrderIdIn(@Param("orderIds") List<Long> orderIds);

    @Query(
            """
      SELECT r FROM SeatReservation r
      WHERE r.seat.id IN :seatIds
      AND r.movieSession.id = :sessionId
      AND r.status = 'RESERVED'
      """)
    List<SeatReservation> findActiveReservationsBySeatIdsAndSession(
            @Param("seatIds") List<Long> seatIds, @Param("sessionId") Long sessionId);
}
