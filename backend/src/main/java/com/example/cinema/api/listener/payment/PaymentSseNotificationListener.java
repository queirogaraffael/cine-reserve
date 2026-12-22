package com.example.cinema.api.listener.payment;

import com.example.cinema.api.domain.payment.event.PixPaymentStatusUpdatedEvent;
import com.example.cinema.api.dto.payment.response.PaymentStatusUpdateEventDTO;
import com.example.cinema.api.gateway.sse.PaymentSseGateway;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PaymentSseNotificationListener {

    private final PaymentSseGateway paymentSseGateway;

    public PaymentSseNotificationListener(PaymentSseGateway paymentSseGateway) {
        this.paymentSseGateway = paymentSseGateway;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPixPaymentStatusUpdated(PixPaymentStatusUpdatedEvent event) {
        PaymentStatusUpdateEventDTO dto =
                new PaymentStatusUpdateEventDTO(event.orderId(), event.status(), event.detail());
        paymentSseGateway.notifyPaymentUpdate(event.orderId(), dto);
    }
}
