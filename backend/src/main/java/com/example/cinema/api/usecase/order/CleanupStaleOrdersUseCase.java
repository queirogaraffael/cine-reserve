package com.example.cinema.api.usecase.order;

import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.service.OrderService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class CleanupStaleOrdersUseCase {

    private final OrderService orderService;

    public CleanupStaleOrdersUseCase(OrderService orderService) {
        this.orderService = orderService;
    }

    @Transactional
    public void execute() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        int deletedCount =
                orderService.deleteByStatusAndCreatedAtBefore(OrderStatus.CREATED, cutoff);
        if (deletedCount > 0) {
            log.info("Faxina de pedidos: {} pedidos CREATED orfaos foram removidos.", deletedCount);
        }
    }
}
