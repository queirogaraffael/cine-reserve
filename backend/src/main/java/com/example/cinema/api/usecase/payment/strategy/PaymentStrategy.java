package com.example.cinema.api.usecase.payment.strategy;

import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;

public interface PaymentStrategy<T extends PaymentRequestDTO> {
    PaymentType getType();

    Class<T> getRequestType();

    PaymentGatewayResult process(OrderPaymentContext purchase, PaymentUserContext user, T request);
}
