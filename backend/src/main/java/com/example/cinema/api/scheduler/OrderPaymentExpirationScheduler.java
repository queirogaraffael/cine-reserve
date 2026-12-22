package com.example.cinema.api.scheduler;

import com.example.cinema.api.usecase.payment.ExpirePendingPaymentsUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderPaymentExpirationScheduler {

    private final ExpirePendingPaymentsUseCase expirePendingPaymentsUseCase;

    public OrderPaymentExpirationScheduler(
            ExpirePendingPaymentsUseCase expirePendingPaymentsUseCase) {
        this.expirePendingPaymentsUseCase = expirePendingPaymentsUseCase;
    }

    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void expirePendingPayments() {
        expirePendingPaymentsUseCase.execute();
    }
}
