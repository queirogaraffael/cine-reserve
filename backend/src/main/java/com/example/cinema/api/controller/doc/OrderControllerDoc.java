package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.order.CreateOrderRequestDTO;
import com.example.cinema.api.dto.order.OrderHistoryResponseDTO;
import com.example.cinema.api.dto.order.OrderResponseDTO;
import com.example.cinema.api.dto.order.OrderSeatSelectionRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Orders")
public interface OrderControllerDoc {

    @Operation(
            summary = "Criar pedido (Etapa 1)",
            description =
                    "Cria um pedido com os tipos de ingresso e quantidades selecionados. "
                            + "Retorna o pedido no status CREATED.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
                @ApiResponse(responseCode = "400", description = "Dados inválidos"),
                @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
                @ApiResponse(
                        responseCode = "404",
                        description = "Sessão ou tipo de ingresso não encontrado"),
                @ApiResponse(
                        responseCode = "409",
                        description = "Sessão não disponível para compra")
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<OrderResponseDTO> createOrder(
            CreateOrderRequestDTO dto, AuthenticatedUser principal);

    @Operation(
            summary = "Selecionar assentos (Etapa 3)",
            description =
                    "Reserva temporariamente os assentos selecionados para o pedido. "
                            + "Retorna o pedido no status WAITING_PAYMENT com TTL de 10 minutos.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Assentos reservados com sucesso"),
                @ApiResponse(responseCode = "400", description = "Quantidade de assentos inválida"),
                @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido ou assento não encontrado"),
                @ApiResponse(
                        responseCode = "409",
                        description = "Assento já reservado por outro usuário")
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<OrderResponseDTO> selectSeats(
            @Parameter(description = "ID do pedido", example = "5891") Long id,
            OrderSeatSelectionRequestDTO dto,
            AuthenticatedUser principal);

    @Operation(
            summary = "Listar meus pedidos (Histórico de Ingressos)",
            description =
                    "Lista o histórico de compras de ingresso do usuário autenticado de forma "
                            + "paginada. Ignora compras que ficaram presas na primeira etapa "
                            + "(carrinhos abandonados).")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Histórico listado com sucesso"),
                @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<OrderHistoryResponseDTO>> getMyOrders(
            @ParameterObject Pageable pageable, AuthenticatedUser principal);
}
