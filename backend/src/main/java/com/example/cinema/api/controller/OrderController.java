package com.example.cinema.api.controller;

import com.example.cinema.api.dto.order.CreateOrderRequestDTO;
import com.example.cinema.api.dto.order.OrderHistoryResponseDTO;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import com.example.cinema.api.dto.order.OrderSeatSelectionRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.order.CreateOrderUseCase;
import com.example.cinema.api.usecase.order.ListUserOrdersUseCase;
import com.example.cinema.api.usecase.order.SelectOrderSeatsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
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

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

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

    @Operation(
            summary = "Criar pedido (Etapa 1)",
            description =
                    "Cria um pedido com os tipos de ingresso e quantidades selecionados. "
                            + "Retorna o pedido no status CREATED.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
                @ApiResponse(responseCode = "400", description = "Dados invÃ¡lidos"),
                @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado"),
                @ApiResponse(
                        responseCode = "404",
                        description = "SessÃ£o ou tipo de ingresso nÃ£o encontrado"),
                @ApiResponse(
                        responseCode = "409",
                        description = "SessÃ£o nÃ£o disponÃ­vel para compra")
            })
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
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

    @Operation(
            summary = "Selecionar assentos (Etapa 3)",
            description =
                    "Reserva temporariamente os assentos selecionados para o pedido. "
                            + "Retorna o pedido no status WAITING_PAYMENT com TTL de 10 minutos.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Assentos reservados com sucesso"),
                @ApiResponse(
                        responseCode = "400",
                        description = "Quantidade de assentos invÃ¡lida"),
                @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado"),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido ou assento nÃ£o encontrado"),
                @ApiResponse(
                        responseCode = "409",
                        description = "Assento jÃ¡ reservado por outro usuÃ¡rio")
            })
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/{id}/seats")
    public ResponseEntity<OrderResponseDTO> selectSeats(
            @Parameter(description = "ID do pedido", example = "5891") @PathVariable Long id,
            @Valid @RequestBody OrderSeatSelectionRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser principal) {

        OrderResponseDTO response = selectOrderSeatsUseCase.execute(id, dto, principal.getId());

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Listar meus pedidos (HistÃ³rico de Ingressos)",
            description =
                    "Lista o histÃ³rico de compras de ingresso do usuÃ¡rio autenticado de forma "
                            + "paginada. Ignora compras que ficaram presas na primeira etapa "
                            + "(carrinhos abandonados).")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "HistÃ³rico listado com sucesso"),
                @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado")
            })
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/me")
    public ResponseEntity<Page<OrderHistoryResponseDTO>> getMyOrders(
            @ParameterObject Pageable pageable,
            @AuthenticationPrincipal AuthenticatedUser principal) {

        Page<OrderHistoryResponseDTO> response =
                listUserOrdersUseCase.execute(principal.getId(), pageable);

        return ResponseEntity.ok(response);
    }
}
