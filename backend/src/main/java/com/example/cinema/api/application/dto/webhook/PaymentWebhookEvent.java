package com.example.cinema.api.application.dto.webhook;

import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentWebhookEvent {

    private String providerPaymentId;
    private int version;
    private String rawPayload;
    private OffsetDateTime receivedAt;
}
