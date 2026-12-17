package com.example.cinema.api.gateway;

import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.CardPaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.card.CardGatewayResult;

public interface CardPaymentGateway {
    CardGatewayResult createCardPayment(
            OrderPaymentContext purchase, PaymentUserContext user, CardPaymentRequestDTO request);
}
