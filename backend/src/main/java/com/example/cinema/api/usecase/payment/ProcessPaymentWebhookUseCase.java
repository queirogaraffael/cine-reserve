package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.gateway.WebhookGateway;
import com.example.cinema.api.gateway.mercadopago.MercadoPagoWebhookValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProcessPaymentWebhookUseCase {

    private final WebhookGateway webhookGateway;
    private final MercadoPagoWebhookValidator hmacValidator;

    public ProcessPaymentWebhookUseCase(
            WebhookGateway webhookGateway, MercadoPagoWebhookValidator hmacValidator) {
        this.webhookGateway = webhookGateway;
        this.hmacValidator = hmacValidator;
    }

    public boolean execute(String signature, String requestId, String notificationJson) {
        if (!hmacValidator.isValid(signature, requestId, notificationJson)) {
            log.warn("Webhook com assinatura invalida rejeitado. requestId={}", requestId);
            return false;
        }

        webhookGateway.processWebhook(notificationJson);
        return true;
    }
}
