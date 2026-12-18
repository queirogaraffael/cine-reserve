package com.example.cinema.api.usecase.order;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.service.OrderService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class HandleOrderPaymentResultUseCase {

    private final OrderService orderService;

    public HandleOrderPaymentResultUseCase(OrderService orderService) {
        this.orderService = orderService;
    }

    @Transactional
    public void execute(Long orderId) {
        Order order =
                orderService.findByIdOrThrow(
                        orderId, "Pedido não encontrado para o evento de pagamento: " + orderId);
        order.moveToStatus(OrderStatus.CONFIRMED);
        orderService.save(order);
    }
}
