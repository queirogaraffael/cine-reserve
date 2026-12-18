package com.example.cinema.api.usecase.order;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.seatreservation.SeatReservation;
import com.example.cinema.api.dto.order.OrderHistoryResponseDTO;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PaymentService;
import com.example.cinema.api.service.PaymentValidationService;
import com.example.cinema.api.service.SeatReservationService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListUserOrdersUseCase {

    private final OrderService orderService;
    private final SeatReservationService seatReservationService;
    private final PaymentService paymentService;
    private final PaymentValidationService paymentValidationService;

    public ListUserOrdersUseCase(
            OrderService orderService,
            SeatReservationService seatReservationService,
            PaymentService paymentService,
            PaymentValidationService paymentValidationService) {
        this.orderService = orderService;
        this.seatReservationService = seatReservationService;
        this.paymentService = paymentService;
        this.paymentValidationService = paymentValidationService;
    }

    @Transactional(readOnly = true)
    public Page<OrderHistoryResponseDTO> execute(UUID userId, Pageable pageable) {
        Page<Order> orders =
                orderService.findAllByUserIdAndStatusNotOrderByCreatedAtDesc(
                        userId, OrderStatus.CREATED, pageable);

        if (orders.isEmpty()) {
            return orders.map(order -> new OrderHistoryResponseDTO());
        }

        List<Long> orderIds =
                orders.getContent().stream().map(Order::getId).collect(Collectors.toList());

        List<SeatReservation> allSeats = seatReservationService.findAllByOrderIdIn(orderIds);
        Map<Long, List<SeatReservation>> seatsByOrderId =
                allSeats.stream().collect(Collectors.groupingBy(res -> res.getOrder().getId()));

        List<OrderPayment> allPayments = paymentService.findAllByOrderIdIn(orderIds);

        Map<Long, OrderPayment> latestPaymentByOrderId =
                allPayments.stream()
                        .collect(
                                Collectors.toMap(
                                        p -> p.getOrder().getId(),
                                        p -> p,
                                        (existing, replacement) ->
                                                existing.getPaymentDate()
                                                                .isAfter(
                                                                        replacement
                                                                                .getPaymentDate())
                                                        ? existing
                                                        : replacement));

        Map<Long, Long> attemptCountByOrderId =
                allPayments.stream()
                        .collect(
                                Collectors.groupingBy(
                                        p -> p.getOrder().getId(), Collectors.counting()));

        return orders.map(
                order -> {
                    List<SeatReservation> orderSeats =
                            seatsByOrderId.getOrDefault(order.getId(), Collections.emptyList());
                    String seatsStr =
                            orderSeats.stream()
                                    .map(res -> res.getSeat().getCode())
                                    .collect(Collectors.joining(", "));

                    OrderPayment latestPayment = latestPaymentByOrderId.get(order.getId());
                    String paymentStatus =
                            (latestPayment != null && latestPayment.getPaymentStatus() != null)
                                    ? latestPayment.getPaymentStatus().name()
                                    : null;

                    boolean isCancelled = order.getStatus() == OrderStatus.CANCELLED;

                    long totalAttempts = attemptCountByOrderId.getOrDefault(order.getId(), 0L);
                    boolean canRetryPayment =
                            paymentValidationService.isEligibleForRetry(
                                    order, latestPayment, totalAttempts);

                    return OrderHistoryResponseDTO.builder()
                            .orderId(order.getId())
                            .exhibitionTitle(
                                    order.getMovieSession().getMovieExhibition().getTitle())
                            .movieImageUrl(
                                    order.getMovieSession()
                                            .getMovieExhibition()
                                            .getMovie()
                                            .getImageUrl())
                            .sessionDate(
                                    LocalDateTime.of(
                                            order.getMovieSession().getShowDate(),
                                            order.getMovieSession().getStartTime()))
                            .reservedAt(order.getCreatedAt())
                            .seats(seatsStr)
                            .total(
                                    order.getTotalPrice() != null
                                            ? order.getTotalPrice().getAmount()
                                            : BigDecimal.ZERO)
                            .paymentStatus(paymentStatus)
                            .isCancelled(isCancelled)
                            .canRetryPayment(canRetryPayment)
                            .build();
                });
    }
}
