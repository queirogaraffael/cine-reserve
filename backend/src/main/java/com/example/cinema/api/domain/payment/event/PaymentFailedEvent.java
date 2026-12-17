package com.example.cinema.api.domain.payment.event;

public record PaymentFailedEvent(Long orderPaymentId, Long orderId, String reason) {}
