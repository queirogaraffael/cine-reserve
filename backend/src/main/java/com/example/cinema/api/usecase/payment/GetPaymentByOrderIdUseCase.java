package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.service.PaymentService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetPaymentByOrderIdUseCase {

    private final PaymentService paymentService;

    public GetPaymentByOrderIdUseCase(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Transactional(readOnly = true)
    public PaymentGetResponseDTO execute(Long orderId, UUID userId) {
        return paymentService.findPaymentByOrderIdAndUserIdOrThrow(orderId, userId);
    }
}
