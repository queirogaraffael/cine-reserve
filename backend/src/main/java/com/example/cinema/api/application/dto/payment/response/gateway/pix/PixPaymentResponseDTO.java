package com.example.cinema.api.application.dto.payment.response.gateway.pix;

import com.example.cinema.api.application.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.domain.payment.PaymentStatus;
import java.time.ZonedDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PixPaymentResponseDTO implements PaymentResponseDTO {

    Long paymentId;
    PaymentStatus paymentStatus;
    String statusDetail;
    String pixCopiaECola;
    String qrCodeBase64;
    String instrucoesUrl;
    ZonedDateTime expirationDate;
}
