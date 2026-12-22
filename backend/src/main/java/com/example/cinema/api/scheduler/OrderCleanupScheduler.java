package com.example.cinema.api.scheduler;

import com.example.cinema.api.usecase.order.CleanupStaleOrdersUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderCleanupScheduler {

    private final CleanupStaleOrdersUseCase cleanupStaleOrdersUseCase;

    public OrderCleanupScheduler(CleanupStaleOrdersUseCase cleanupStaleOrdersUseCase) {
        this.cleanupStaleOrdersUseCase = cleanupStaleOrdersUseCase;
    }

    @Scheduled(cron = "0 0 3 * * ?") // Todos os dias as 3 da manha
    public void cleanupStaleOrders() {
        cleanupStaleOrdersUseCase.execute();
    }
}
