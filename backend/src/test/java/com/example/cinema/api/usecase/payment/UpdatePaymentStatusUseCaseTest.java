package com.example.cinema.api.usecase.payment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.domain.payment.event.PaymentConfirmedEvent;
import com.example.cinema.api.domain.payment.event.PixPaymentStatusUpdatedEvent;
import com.example.cinema.api.dto.webhook.ExternalPaymentSnapshot;
import com.example.cinema.api.exception.InvalidPaymentSnapshotException;
import com.example.cinema.api.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class UpdatePaymentStatusUseCaseTest {

    @Mock private PaymentService paymentService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private UpdatePaymentStatusUseCase updatePaymentStatusUseCase;

    @Test
    void executeShouldThrowWhenExternalReferenceIsNull() {
        ExternalPaymentSnapshot snapshot =
                new ExternalPaymentSnapshot(null, "approved", "accredited", "MERCADO_PAGO");

        assertThrows(
                InvalidPaymentSnapshotException.class,
                () -> updatePaymentStatusUseCase.execute(snapshot));
    }

    @Test
    void executeShouldUpdatePixPaymentAndPublishEventsOnApproval() {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(99L);
        when(order.getStatus()).thenReturn(OrderStatus.WAITING_PAYMENT);

        OrderPayment payment = mock(OrderPayment.class);
        when(payment.getId()).thenReturn(50L);
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PENDING);
        when(payment.getPaymentMethod()).thenReturn(PaymentType.PIX);
        when(payment.getOrder()).thenReturn(order);

        when(paymentService.findByIdOrThrow(
                        50L, "Pagamento nao encontrado para orderPaymentId: 50"))
                .thenReturn(payment);

        ExternalPaymentSnapshot snapshot =
                new ExternalPaymentSnapshot(50L, "approved", "accredited", "MERCADO_PAGO");

        updatePaymentStatusUseCase.execute(snapshot);

        verify(paymentService).save(payment);
        verify(eventPublisher).publishEvent(any(PixPaymentStatusUpdatedEvent.class));
        verify(eventPublisher).publishEvent(any(PaymentConfirmedEvent.class));
    }
}
