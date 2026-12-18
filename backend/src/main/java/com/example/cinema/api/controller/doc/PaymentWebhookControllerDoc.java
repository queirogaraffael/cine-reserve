package com.example.cinema.api.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Webhooks")
public interface PaymentWebhookControllerDoc {

    @Operation(
            summary = "Receber notificação de pagamento (Mercado Pago)",
            description =
                    "Recebe e processa webhooks do Mercado Pago. Valida a assinatura "
                            + "(HMAC-SHA256) usando o header x-signature e o requestId para "
                            + "garantir a autenticidade.")
    ResponseEntity<Void> receiveNotification(
            String signature, String requestId, String notificationJson);
}
