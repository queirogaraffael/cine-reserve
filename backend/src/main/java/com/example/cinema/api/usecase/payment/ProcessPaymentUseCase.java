package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.domain.payment.event.PaymentCardInitiatedEvent;
import com.example.cinema.api.domain.payment.exception.OrderAlreadyPaidException;
import com.example.cinema.api.domain.payment.exception.PaymentAlreadyInProgressException;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PaymentService;
import com.example.cinema.api.service.UserService;
import com.example.cinema.api.usecase.payment.strategy.PaymentContext;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProcessPaymentUseCase {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final PaymentContext paymentContext;
    private final ApplicationEventPublisher eventPublisher;

    public ProcessPaymentUseCase(
            OrderService orderService,
            PaymentService paymentService,
            UserService userService,
            PaymentContext paymentContext,
            ApplicationEventPublisher eventPublisher) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.userService = userService;
        this.paymentContext = paymentContext;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentResponseDTO execute(
            Long orderId, PaymentRequestDTO paymentRequestDTO, UUID userId, String idempotencyKey) {
        Order order =
                orderService.findByIdAndUserIdOrThrow(
                        orderId, userId, "Pedido não encontrado ou não pertence ao usuário");

        paymentService
                .findLatestByOrderId(orderId)
                .ifPresent(
                        p -> {
                            if (p.getPaymentStatus() == PaymentStatus.APPROVED) {
                                throw new OrderAlreadyPaidException(
                                        "Este pedido já possui um pagamento aprovado.");
                            }
                            if (p.getPaymentStatus() == PaymentStatus.PENDING
                                    || p.getPaymentStatus() == PaymentStatus.IN_PROCESS
                                    || p.getPaymentStatus() == PaymentStatus.AUTHORIZED) {
                                throw new PaymentAlreadyInProgressException(
                                        "Já existe um pagamento em andamento para este pedido.");
                            }
                        });

        order.getMovieSession().validateAvailabilityForPayment();

        User user = userService.findById(userId);

        OrderPayment payment =
                new OrderPayment(order, paymentRequestDTO.getPaymentType(), idempotencyKey);
        OrderPayment savedPayment = paymentService.save(payment);

        OrderPaymentContext purchaseCtx = OrderPaymentContext.from(order, savedPayment);
        PaymentUserContext userCtx = PaymentUserContext.from(user);

        PaymentGatewayResult gatewayResult;
        try {
            gatewayResult = paymentContext.execute(purchaseCtx, userCtx, paymentRequestDTO);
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
