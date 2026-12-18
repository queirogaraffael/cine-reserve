package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.OrderControllerDoc;
import com.example.cinema.api.dto.order.CreateOrderRequestDTO;
import com.example.cinema.api.dto.order.OrderHistoryResponseDTO;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import com.example.cinema.api.dto.order.OrderSeatSelectionRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.order.CreateOrderUseCase;
import com.example.cinema.api.usecase.order.ListUserOrdersUseCase;
import com.example.cinema.api.usecase.order.SelectOrderSeatsUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/orders")
public class OrderController implements OrderControllerDoc {

    private final CreateOrderUseCase createOrderUseCase;
    private final SelectOrderSeatsUseCase selectOrderSeatsUseCase;
    private final ListUserOrdersUseCase listUserOrdersUseCase;

    public OrderController(
            CreateOrderUseCase createOrderUseCase,
            SelectOrderSeatsUseCase selectOrderSeatsUseCase,
            ListUserOrdersUseCase listUserOrdersUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.selectOrderSeatsUseCase = selectOrderSeatsUseCase;
        this.listUserOrdersUseCase = listUserOrdersUseCase;
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(
            @Valid @RequestBody CreateOrderRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        OrderResponseDTO response = createOrderUseCase.execute(dto, principal.getId());

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(response.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{id}/seats")
    public ResponseEntity<OrderResponseDTO> selectSeats(
            @PathVariable Long id,
            @Valid @RequestBody OrderSeatSelectionRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        OrderResponseDTO response = selectOrderSeatsUseCase.execute(id, dto, principal.getId());
        return ResponseEntity.ok(response);
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<Page<OrderHistoryResponseDTO>> getMyOrders(
            Pageable pageable, @AuthenticationPrincipal AuthenticatedUser principal) {
        Page<OrderHistoryResponseDTO> response =
                listUserOrdersUseCase.execute(principal.getId(), pageable);
        return ResponseEntity.ok(response);
    }
}
