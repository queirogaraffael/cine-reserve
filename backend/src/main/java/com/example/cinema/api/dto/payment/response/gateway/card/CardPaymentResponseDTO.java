package com.example.cinema.api.dto.payment.response.gateway.card;

import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CardPaymentResponseDTO implements PaymentResponseDTO {

    Long paymentId;
    PaymentStatus paymentStatus;
    String statusDetail;
    String lastFourDigits;
    Integer installments;
    String paymentMethodId;
}
