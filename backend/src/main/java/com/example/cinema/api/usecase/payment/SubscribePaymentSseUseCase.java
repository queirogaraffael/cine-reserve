package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.domain.order.exception.OrderNotFoundException;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PaymentSseEmitterService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class SubscribePaymentSseUseCase {

    private final OrderService orderService;
    private final PaymentSseEmitterService paymentSseEmitterService;

    public SubscribePaymentSseUseCase(
            OrderService orderService, PaymentSseEmitterService paymentSseEmitterService) {
        this.orderService = orderService;
        this.paymentSseEmitterService = paymentSseEmitterService;
    }

    public SseEmitter execute(Long orderId, UUID userId) {
        if (!orderService.existsByIdAndUserId(orderId, userId)) {
            throw new OrderNotFoundException("Pedido não encontrado ou não pertence ao usuário");
        }
        return paymentSseEmitterService.subscribe(orderId);
    }
}
