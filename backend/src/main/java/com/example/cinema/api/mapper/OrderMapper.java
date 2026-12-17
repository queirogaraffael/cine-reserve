package com.example.cinema.api.mapper;

import com.example.cinema.api.domain.common.Money;
import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderItem;
import com.example.cinema.api.dto.order.OrderItemResponseDTO;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import java.math.BigDecimal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().getValue())")
    @Mapping(target = "sessionId", source = "movieSession.id")
    @Mapping(target = "items", source = "orderItems")
    OrderResponseDTO toResponseDTO(Order order);

    @Mapping(target = "ticketTypeId", source = "ticketType.id")
    @Mapping(target = "ticketTypeName", source = "ticketType.name")
    @Mapping(target = "category", expression = "java(item.getTicketType().getCategory().name())")
    OrderItemResponseDTO toItemResponseDTO(OrderItem item);

    default BigDecimal map(Money money) {
        return money != null ? money.getAmount() : BigDecimal.ZERO;
    }
}
