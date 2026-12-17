package com.example.cinema.api.service.payment.strategy;

import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.CardPaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.gateway.CardPaymentGateway;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentStrategy implements PaymentStrategy<CardPaymentRequestDTO> {

    private final CardPaymentGateway paymentGatewayService;

    public CardPaymentStrategy(CardPaymentGateway paymentGatewayService) {
        this.paymentGatewayService = paymentGatewayService;
    }

    @Override
    public PaymentType getType() {
        return PaymentType.CARD;
    }

    @Override
    public Class<CardPaymentRequestDTO> getRequestType() {
        return CardPaymentRequestDTO.class;
    }

    @Override
    public PaymentGatewayResult process(
            OrderPaymentContext purchase, PaymentUserContext user, CardPaymentRequestDTO request) {
        return paymentGatewayService.createCardPayment(purchase, user, request);
    }
}
