package com.example.cinema.api.service;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.domain.order.exception.OrderNotFoundException;
import com.example.cinema.api.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public Page<Order> findAllByUserIdAndStatusNotOrderByCreatedAtDesc(
            UUID userId, OrderStatus excludedStatus, Pageable pageable) {
        return orderRepository.findAllByUserIdAndStatusNotOrderByCreatedAtDesc(
                userId, excludedStatus, pageable);
    }

    @Transactional(readOnly = true)
    public Order findByIdOrThrow(Long orderId, String notFoundMessage) {
        return orderRepository
                .findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public Order findByIdAndUserIdOrThrow(Long orderId, UUID userId, String notFoundMessage) {
        return orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public boolean existsByIdAndUserId(Long orderId, UUID userId) {
        return orderRepository.existsByIdAndUserId(orderId, userId);
    }

    @Transactional
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    @Transactional
    public int deleteByStatusAndCreatedAtBefore(OrderStatus status, LocalDateTime cutoff) {
        return orderRepository.deleteByStatusAndCreatedAtBefore(status, cutoff);
    }

    @Transactional
    public int cancelExpiredWaitingOrders(LocalDateTime now) {
        return orderRepository.cancelExpiredWaitingOrders(now);
    }
}
