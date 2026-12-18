package com.example.cinema.api.usecase.order;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.movie.exception.MovieSessionNotAvailableForPurchaseException;
import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.order.exception.InvalidSeatSelectionException;
import com.example.cinema.api.dto.order.OrderSeatSelectionRequestDTO;
import com.example.cinema.api.mapper.OrderMapper;
import com.example.cinema.api.service.OrderService;
import com.example.cinema.api.service.SeatReservationService;
import com.example.cinema.api.service.SeatService;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SelectOrderSeatsUseCaseTest {

    @Mock private OrderService orderService;
    @Mock private SeatService seatService;
    @Mock private SeatReservationService seatReservationService;
    @Mock private OrderMapper orderMapper;

    @InjectMocks private SelectOrderSeatsUseCase selectOrderSeatsUseCase;

    @Test
    void executeShouldThrowWhenSessionNotAvailableForReservation() {
        Long orderId = 1L;
        UUID userId = UUID.randomUUID();
        Order order = mock(Order.class);
        MovieSession session = mock(MovieSession.class);

        when(orderService.findByIdAndUserIdOrThrow(orderId, userId, "Pedido não encontrado."))
                .thenReturn(order);
        when(order.getMovieSession()).thenReturn(session);
        Mockito.doThrow(
                        new MovieSessionNotAvailableForPurchaseException(
                                "Sessão não está disponível para compra."))
                .when(session)
                .validateAvailabilityForReservation();

        OrderSeatSelectionRequestDTO dto = new OrderSeatSelectionRequestDTO();

        assertThrows(
                MovieSessionNotAvailableForPurchaseException.class,
                () -> selectOrderSeatsUseCase.execute(orderId, dto, userId));
    }

    @Test
    void executeShouldThrowWhenSeatCountDoesNotMatchOrderTickets() {
        Long orderId = 1L;
        UUID userId = UUID.randomUUID();
        Order order = mock(Order.class);
        MovieSession session = mock(MovieSession.class);

        when(orderService.findByIdAndUserIdOrThrow(orderId, userId, "Pedido não encontrado."))
                .thenReturn(order);
        when(order.getMovieSession()).thenReturn(session);
        when(order.getTotalTicketsCount()).thenReturn(2);

        OrderSeatSelectionRequestDTO dto = mock(OrderSeatSelectionRequestDTO.class);
        when(dto.getSeatIds()).thenReturn(Set.of(10L));

        assertThrows(
                InvalidSeatSelectionException.class,
                () -> selectOrderSeatsUseCase.execute(orderId, dto, userId));
    }
}
