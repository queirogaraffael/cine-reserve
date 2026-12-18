package com.example.cinema.api.usecase.order;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderStatus;
import com.example.cinema.api.domain.order.exception.InvalidSeatSelectionException;
import com.example.cinema.api.domain.order.exception.SeatAlreadyReservedException;
import com.example.cinema.api.domain.room.Seat;
import com.example.cinema.api.domain.seatreservation.SeatReservation;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import com.example.cinema.api.dto.order.OrderSeatSelectionRequestDTO;
import com.example.cinema.api.mapper.OrderMapper;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.SeatReservationService;
import com.example.cinema.api.service.SeatService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SelectOrderSeatsUseCase {

    private static final int RESERVATION_TTL_MINUTES = 10;

    private final OrderService orderService;
    private final SeatService seatService;
    private final SeatReservationService seatReservationService;
    private final OrderMapper orderMapper;

    public SelectOrderSeatsUseCase(
            OrderService orderService,
            SeatService seatService,
            SeatReservationService seatReservationService,
            OrderMapper orderMapper) {
        this.orderService = orderService;
        this.seatService = seatService;
        this.seatReservationService = seatReservationService;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponseDTO execute(Long orderId, OrderSeatSelectionRequestDTO dto, UUID userId) {
        Order order =
                orderService.findByIdAndUserIdOrThrow(orderId, userId, "Pedido não encontrado.");

        order.getMovieSession().validateAvailabilityForReservation();

        Set<Long> seatIds = dto.getSeatIds();

        if (seatIds.size() != order.getTotalTicketsCount()) {
            throw new InvalidSeatSelectionException(
                    "Quantidade de assentos inválida. Esperado: "
                            + order.getTotalTicketsCount()
                            + ", recebido: "
                            + seatIds.size());
        }

        List<SeatReservation> existingReservations =
                seatReservationService.findActiveReservationsBySeatIdsAndSession(
                        new ArrayList<>(seatIds), order.getMovieSession().getId());

        if (!existingReservations.isEmpty()) {
            String takenCodes =
                    existingReservations.stream()
                            .map(r -> r.getSeat().getCode())
                            .collect(Collectors.joining(", "));
            throw new SeatAlreadyReservedException("Assento(s) já reservado(s): " + takenCodes);
        }

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(RESERVATION_TTL_MINUTES);

        for (Long seatId : seatIds) {
            Seat seat =
                    seatService
                            .findById(seatId)
                            .orElseThrow(
                                    () ->
                                            new InvalidSeatSelectionException(
                                                    "Assento não encontrado: " + seatId));

            SeatReservation reservation = new SeatReservation(order.getMovieSession(), seat, order);
            seatReservationService.save(reservation);
        }

        order.markReservationExpiry(expiresAt);
        order.moveToStatus(OrderStatus.WAITING_PAYMENT);

        Order saved = orderService.save(order);

        return orderMapper.toResponseDTO(saved);
    }
}
