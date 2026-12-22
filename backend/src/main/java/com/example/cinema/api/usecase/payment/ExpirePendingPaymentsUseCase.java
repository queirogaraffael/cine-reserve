package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.service.PaymentService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class ExpirePendingPaymentsUseCase {

    private final PaymentService paymentService;

    public ExpirePendingPaymentsUseCase(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Transactional
    public void execute() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
        int updated = paymentService.expirePendingPaymentsOlderThan(cutoff);
        if (updated > 0) {
            log.info("Expirados {} pagamentos que ficaram travados em PENDING", updated);
        }
    }
}
