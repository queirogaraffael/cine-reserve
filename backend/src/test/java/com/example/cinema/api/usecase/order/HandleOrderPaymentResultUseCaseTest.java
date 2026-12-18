package com.example.cinema.api.usecase.order;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HandleOrderPaymentResultUseCaseTest {

    @Mock private OrderService orderService;

    @InjectMocks private HandleOrderPaymentResultUseCase handleOrderPaymentResultUseCase;

    @Test
    void executeShouldConfirmOrderAndSave() {
        Order order = mock(Order.class);
        when(orderService.findByIdOrThrow(
                        42L, "Pedido não encontrado para o evento de pagamento: 42"))
                .thenReturn(order);

        handleOrderPaymentResultUseCase.execute(42L);

        verify(order).moveToStatus(OrderStatus.CONFIRMED);
        verify(orderService).save(order);
    }
}
