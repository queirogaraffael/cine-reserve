package com.example.cinema.api.config.scheduler;

import com.example.cinema.api.repository.OrderRepository;
import com.example.cinema.api.repository.SeatReservationRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SeatReservationExpirationScheduler {

    private final SeatReservationRepository reservationRepository;
    private final OrderRepository orderRepository;

    @Scheduled(fixedRateString = "${seat.reservation.expiration.fixed-rate-ms}")
    @Transactional
    public void expireOldReservations() {
        int canceledOrders = orderRepository.cancelExpiredWaitingOrders(LocalDateTime.now());
        if (canceledOrders > 0) {
            log.info("Cancelou {} pedidos expirados (status WAITING_PAYMENT).", canceledOrders);
        }
        reservationRepository.expireOldReservations(LocalDateTime.now());
    }
}
