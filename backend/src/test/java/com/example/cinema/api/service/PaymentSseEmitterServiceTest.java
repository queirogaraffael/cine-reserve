package com.example.cinema.api.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.dto.payment.response.PaymentStatusUpdateEventDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

class PaymentSseEmitterServiceTest {

    private PaymentSseEmitterService emitterService;

    @BeforeEach
    void setUp() {
        emitterService = new PaymentSseEmitterService(600_000L);
    }

    @Test
    void subscribe_ReturnsEmitter() {
        SseEmitter emitter = emitterService.subscribe(1L);
        assertNotNull(emitter);
    }

    @Test
    void notifyPaymentUpdate_DoesNotThrow_WhenNoSubscriber() {
        PaymentStatusUpdateEventDTO update =
                new PaymentStatusUpdateEventDTO(1L, PaymentStatus.APPROVED, "Pagamento aprovado");
        emitterService.notifyPaymentUpdate(1L, update);
    }
}
