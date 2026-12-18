package com.example.cinema.api.controller;

import com.example.cinema.api.usecase.payment.ProcessPaymentWebhookUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Webhooks")
@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final ProcessPaymentWebhookUseCase processPaymentWebhookUseCase;

    public PaymentWebhookController(ProcessPaymentWebhookUseCase processPaymentWebhookUseCase) {
        this.processPaymentWebhookUseCase = processPaymentWebhookUseCase;
    }

    @Operation(
            summary = "Receber notificação de pagamento (Mercado Pago)",
            description =
                    "Recebe e processa webhooks do Mercado Pago. Valida a assinatura "
                            + "(HMAC-SHA256) usando o header x-signature e o requestId para "
                            + "garantir a autenticidade.")
    @PostMapping("/payment")
    public ResponseEntity<Void> receiveNotification(
            @RequestHeader("x-signature") String signature,
            @RequestHeader("x-request-id") String requestId,
            @RequestBody String notificationJson) {

        if (!processPaymentWebhookUseCase.execute(signature, requestId, notificationJson)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok().build();
    }
}
