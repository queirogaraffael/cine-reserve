package com.example.cinema.api.listener.order;

import com.example.cinema.api.domain.payment.event.PaymentConfirmedEvent;
import com.example.cinema.api.usecase.order.HandleOrderPaymentResultUseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderPaymentListener {

    private final HandleOrderPaymentResultUseCase handleOrderPaymentResultUseCase;

    public OrderPaymentListener(HandleOrderPaymentResultUseCase handleOrderPaymentResultUseCase) {
        this.handleOrderPaymentResultUseCase = handleOrderPaymentResultUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void onPaymentApproved(PaymentConfirmedEvent event) {
        handleOrderPaymentResultUseCase.execute(event.orderId());
    }
}
