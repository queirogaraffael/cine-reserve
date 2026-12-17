package com.example.cinema.api.dto.payment.requests;

import com.example.cinema.api.domain.payment.PaymentType;

public interface PaymentRequestDTO {
    PaymentType getPaymentType();
}
