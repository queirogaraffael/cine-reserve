package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.service.PaymentService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetPaymentByIdUseCase {

    private final PaymentService paymentService;

    public GetPaymentByIdUseCase(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Transactional(readOnly = true)
    public PaymentGetResponseDTO execute(Long idPayment) {
        return paymentService.findPaymentByIdOrThrow(idPayment);
    }
}
