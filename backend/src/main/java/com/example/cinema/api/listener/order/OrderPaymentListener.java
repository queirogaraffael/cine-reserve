package com.example.cinema.api.listener.order;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.domain.order.exception.OrderNotFoundException;
import com.example.cinema.api.domain.payment.event.PaymentConfirmedEvent;
import com.example.cinema.api.repository.OrderRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderPaymentListener {

    private final OrderRepository orderRepository;

    public OrderPaymentListener(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void onPaymentApproved(PaymentConfirmedEvent event) {
        Order order =
                orderRepository
                        .findById(event.orderId())
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Pedido não encontrado para o evento de pagamento: "
                                                        + event.orderId()));

        order.moveToStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
    }
}
