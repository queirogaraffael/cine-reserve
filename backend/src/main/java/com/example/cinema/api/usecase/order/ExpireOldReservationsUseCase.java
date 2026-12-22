package com.example.cinema.api.usecase.order;

import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.SeatReservationService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class ExpireOldReservationsUseCase {

    private final SeatReservationService seatReservationService;
    private final OrderService orderService;

    public ExpireOldReservationsUseCase(
            SeatReservationService seatReservationService, OrderService orderService) {
        this.seatReservationService = seatReservationService;
        this.orderService = orderService;
    }

    @Transactional
    public void execute() {
        LocalDateTime now = LocalDateTime.now();
        int canceledOrders = orderService.cancelExpiredWaitingOrders(now);
        if (canceledOrders > 0) {
            log.info("Cancelou {} pedidos expirados (status WAITING_PAYMENT).", canceledOrders);
        }
        seatReservationService.expireOldReservations(now);
    }
}
