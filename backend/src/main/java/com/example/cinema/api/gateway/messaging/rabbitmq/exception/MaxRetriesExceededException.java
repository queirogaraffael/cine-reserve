package com.example.cinema.api.gateway.messaging.rabbitmq.exception;

public class MaxRetriesExceededException extends RuntimeException {
    public MaxRetriesExceededException(String providerPaymentId) {
        super("Número máximo de tentativas excedido para o pagamento " + providerPaymentId);
    }
}
