package com.example.cinema.api.usecase.payment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.domain.payment.exception.OrderAlreadyPaidException;
import com.example.cinema.api.domain.payment.exception.PaymentAlreadyInProgressException;
import com.example.cinema.api.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PaymentService;
import com.example.cinema.api.service.UserService;
import com.example.cinema.api.usecase.payment.strategy.PaymentContext;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class ProcessPaymentUseCaseTest {

    @Mock private OrderService orderService;
    @Mock private PaymentService paymentService;
    @Mock private UserService userService;
    @Mock private PaymentContext paymentContext;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private ProcessPaymentUseCase processPaymentUseCase;

    @Test
    void executeShouldThrowWhenOrderAlreadyPaid() {
        Long orderId = 10L;
        UUID userId = UUID.randomUUID();
        Order order = mock(Order.class);
        OrderPayment approvedPayment = mock(OrderPayment.class);
        when(approvedPayment.getPaymentStatus()).thenReturn(PaymentStatus.APPROVED);
        when(orderService.findByIdAndUserIdOrThrow(
                        orderId, userId, "Pedido não encontrado ou não pertence ao usuário"))
                .thenReturn(order);
        when(paymentService.findLatestByOrderId(orderId)).thenReturn(Optional.of(approvedPayment));

        PaymentRequestDTO requestDTO = mock(PaymentRequestDTO.class);

        assertThrows(
                OrderAlreadyPaidException.class,
                () -> processPaymentUseCase.execute(orderId, requestDTO, userId, "idem-1"));
    }

    @Test
    void executeShouldThrowWhenPaymentAlreadyInProgress() {
        Long orderId = 10L;
        UUID userId = UUID.randomUUID();
        Order order = mock(Order.class);
        OrderPayment pendingPayment = mock(OrderPayment.class);
        when(pendingPayment.getPaymentStatus()).thenReturn(PaymentStatus.PENDING);
        when(orderService.findByIdAndUserIdOrThrow(
                        orderId, userId, "Pedido não encontrado ou não pertence ao usuário"))
                .thenReturn(order);
        when(paymentService.findLatestByOrderId(orderId)).thenReturn(Optional.of(pendingPayment));

        PaymentRequestDTO requestDTO = mock(PaymentRequestDTO.class);

        assertThrows(
                PaymentAlreadyInProgressException.class,
                () -> processPaymentUseCase.execute(orderId, requestDTO, userId, "idem-1"));
    }
}
