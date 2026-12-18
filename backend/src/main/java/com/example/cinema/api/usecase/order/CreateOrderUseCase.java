package com.example.cinema.api.usecase.order;

import com.example.cinema.api.domain.common.Money;
import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.OrderItem;
import com.example.cinema.api.domain.order.event.OrderCreatedEvent;
import com.example.cinema.api.domain.promotion.Promotion;
import com.example.cinema.api.domain.ticket.TicketType;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.order.CreateOrderRequestDTO;
import com.example.cinema.api.dto.order.OrderItemRequestDTO;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import com.example.cinema.api.mapper.OrderMapper;
import com.example.cinema.api.service.MovieSessionService;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.PromotionService;
import com.example.cinema.api.service.TicketTypeService;
import com.example.cinema.api.service.UserService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateOrderUseCase {

    private static final BigDecimal SERVICE_FEE_PER_TICKET = new BigDecimal("2.50");

    private final OrderService orderService;
    private final MovieSessionService movieSessionService;
    private final TicketTypeService ticketTypeService;
    private final PromotionService promotionService;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;

    public CreateOrderUseCase(
            OrderService orderService,
            MovieSessionService movieSessionService,
            TicketTypeService ticketTypeService,
            PromotionService promotionService,
            UserService userService,
            OrderMapper orderMapper,
            ApplicationEventPublisher eventPublisher) {
        this.orderService = orderService;
        this.movieSessionService = movieSessionService;
        this.ticketTypeService = ticketTypeService;
        this.promotionService = promotionService;
        this.userService = userService;
        this.orderMapper = orderMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public OrderResponseDTO execute(CreateOrderRequestDTO dto, UUID userId) {
        User user = userService.findById(userId);
        MovieSession session =
                movieSessionService.findByIdOrThrow(dto.getSessionId(), "Sessão não encontrada.");

        session.validateAvailabilityForReservation();

        Order order = new Order(user, session);

        Map<Long, Integer> groupedItems =
                dto.getItems().stream()
                        .collect(
                                Collectors.toMap(
                                        OrderItemRequestDTO::getTicketTypeId,
                                        OrderItemRequestDTO::getQuantity,
                                        Integer::sum));

        List<Promotion> activePromotions =
                promotionService.findActiveByCinemaId(session.getCinemaRoom().getCinema().getId());
        Promotion appliedPromotion =
                activePromotions.stream()
                        .filter(p -> p.appliesTo(session))
                        .findFirst()
                        .orElse(null);

        for (Map.Entry<Long, Integer> entry : groupedItems.entrySet()) {
            TicketType ticketType = ticketTypeService.findByIdOrThrow(entry.getKey());
            BigDecimal unitPrice = ticketType.getPrice();

            if (appliedPromotion != null) {
                if (appliedPromotion.getFixedPrice() != null) {
                    unitPrice = appliedPromotion.getFixedPrice();
                } else if (appliedPromotion.getDiscountPercentage() != null) {
                    unitPrice =
                            unitPrice.multiply(
                                    BigDecimal.ONE.subtract(
                                            appliedPromotion
                                                    .getDiscountPercentage()
                                                    .divide(BigDecimal.valueOf(100))));
                }
            }

            OrderItem item = new OrderItem(order, ticketType, entry.getValue(), unitPrice);
            order.addItem(item);
        }

        BigDecimal serviceFee =
                SERVICE_FEE_PER_TICKET.multiply(BigDecimal.valueOf(order.getTotalTicketsCount()));
        order.applyServiceFee(Money.of(serviceFee));

        Order saved = orderService.save(order);

        eventPublisher.publishEvent(
                new OrderCreatedEvent(
                        saved.getId(),
                        user.getId(),
                        saved.getTotalPrice().getAmount(),
                        saved.getCreatedAt()));

        return orderMapper.toResponseDTO(saved);
    }
}
