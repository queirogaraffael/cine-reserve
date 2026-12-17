package com.example.cinema.api.dto.payment.response.gateway.pix;

import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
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
