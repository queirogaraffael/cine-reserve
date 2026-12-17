package com.example.cinema.api.domain.payment.event;

public record PaymentConfirmedEvent(Long orderPaymentId, Long orderId) {}
