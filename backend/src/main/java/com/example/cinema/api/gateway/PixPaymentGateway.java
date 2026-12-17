package com.example.cinema.api.gateway;

import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PixPaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.pix.PixGatewayResult;

public interface PixPaymentGateway {
    PixGatewayResult createPixPayment(
            OrderPaymentContext purchase, PaymentUserContext user, PixPaymentRequestDTO request);
}
