package com.example.cinema.api.service.payment.strategy;

import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PixPaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.gateway.PixPaymentGateway;
import org.springframework.stereotype.Component;

@Component
public class PixPaymentStrategy implements PaymentStrategy<PixPaymentRequestDTO> {

    private final PixPaymentGateway paymentGatewayService;

    public PixPaymentStrategy(PixPaymentGateway paymentGatewayService) {
        this.paymentGatewayService = paymentGatewayService;
    }

    @Override
    public PaymentType getType() {
        return PaymentType.PIX;
    }

    @Override
    public Class<PixPaymentRequestDTO> getRequestType() {
        return PixPaymentRequestDTO.class;
    }

    @Override
    public PaymentGatewayResult process(
            OrderPaymentContext purchase, PaymentUserContext user, PixPaymentRequestDTO request) {
        return paymentGatewayService.createPixPayment(purchase, user, request);
    }
}
