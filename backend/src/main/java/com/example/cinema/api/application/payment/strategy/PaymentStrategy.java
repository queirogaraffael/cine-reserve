package com.example.cinema.api.application.payment.strategy;

import com.example.cinema.api.application.dto.payment.OrderPaymentContext;
import com.example.cinema.api.application.dto.payment.PaymentUserContext;
import com.example.cinema.api.application.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.application.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.domain.payment.PaymentType;

public interface PaymentStrategy<T extends PaymentRequestDTO> {
    PaymentType getType();

    Class<T> getRequestType();

    PaymentGatewayResult process(OrderPaymentContext purchase, PaymentUserContext user, T request);
}
