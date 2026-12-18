package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.domain.payment.event.PaymentCardInitiatedEvent;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PaymentService;
import com.example.cinema.api.service.PaymentValidationService;
import com.example.cinema.api.service.UserService;
import com.example.cinema.api.usecase.payment.strategy.PaymentContext;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RetryPaymentUseCase {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final PaymentContext paymentContext;
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentValidationService paymentValidationService;

    public RetryPaymentUseCase(
            OrderService orderService,
            PaymentService paymentService,
            UserService userService,
            PaymentContext paymentContext,
            ApplicationEventPublisher eventPublisher,
            PaymentValidationService paymentValidationService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.userService = userService;
        this.paymentContext = paymentContext;
        this.eventPublisher = eventPublisher;
        this.paymentValidationService = paymentValidationService;
    }

    @Transactional
    public PaymentResponseDTO execute(
            Long orderId, PaymentRequestDTO requestDTO, UUID userId, String idempotencyKey) {
        Order order =
                orderService.findByIdAndUserIdOrThrow(
                        orderId, userId, "Pedido não encontrado ou não pertence ao usuário");

        OrderPayment latestPayment = paymentService.findLatestByOrderId(orderId).orElse(null);
        long totalAttempts = paymentService.countByOrderId(orderId);

        paymentValidationService.validateRetry(order, latestPayment, totalAttempts);

        User user = userService.findById(userId);

        OrderPayment payment = new OrderPayment(order, requestDTO.getPaymentType(), idempotencyKey);
        OrderPayment savedPayment = paymentService.save(payment);

        OrderPaymentContext purchaseCtx = OrderPaymentContext.from(order, savedPayment);
        PaymentUserContext userCtx = PaymentUserContext.from(user);

        PaymentGatewayResult gatewayResult;
        try {
            gatewayResult = paymentContext.execute(purchaseCtx, userCtx, requestDTO);
        } catch (Exception e) {
            savedPayment.registerTransaction(
                    PaymentStatus.FAILED, "GATEWAY_ERROR", e.getMessage(), LocalDateTime.now());
            paymentService.save(savedPayment);
            throw e;
        }

        savedPayment.setProviderPaymentId(gatewayResult.providerPaymentId());
        savedPayment.registerTransaction(
                PaymentStatus.fromValue(gatewayResult.status()),
                "GATEWAY_RESPONSE",
                gatewayResult.statusDetail(),
                LocalDateTime.now());

        paymentService.save(savedPayment);

        if (savedPayment.getPaymentMethod() == PaymentType.CARD) {
            eventPublisher.publishEvent(
                    new PaymentCardInitiatedEvent(
                            savedPayment.getId(),
                            user.getId(),
                            savedPayment.getPaymentDate(),
                            order.getTotalPrice().getAmount()));
        }

        return gatewayResult.toResponseDTO(savedPayment.getId());
    }
}
