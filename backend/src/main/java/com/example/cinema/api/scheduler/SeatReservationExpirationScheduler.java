package com.example.cinema.api.scheduler;

import com.example.cinema.api.usecase.order.ExpireOldReservationsUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SeatReservationExpirationScheduler {

    private final ExpireOldReservationsUseCase expireOldReservationsUseCase;

    public SeatReservationExpirationScheduler(
            ExpireOldReservationsUseCase expireOldReservationsUseCase) {
        this.expireOldReservationsUseCase = expireOldReservationsUseCase;
    }

    @Scheduled(fixedRateString = "${seat.reservation.expiration.fixed-rate-ms}")
    public void expireOldReservations() {
        expireOldReservationsUseCase.execute();
    }
}
