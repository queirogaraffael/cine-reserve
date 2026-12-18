package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.room.RoomRequestDTO;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

@Tag(name = "Rooms")
public interface RoomControllerDoc {

    @Operation(summary = "Criar nova sala", description = "Cria uma nova sala")
    @ApiResponse(responseCode = "201", description = "Sala criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<RoomResponseDTO> createRoom(RoomRequestDTO dto, AuthenticatedUser user);

    @Operation(summary = "Buscar sala por ID", description = "Busca uma sala pelo ID")
    @ApiResponse(responseCode = "200", description = "Sala encontrada")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<RoomResponseDTO> getRoomById(Long id);

    @Operation(
            summary = "Busca paginada de todas as salas",
            description = "Busca todas as salas com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de salas encontrada")
    @ApiResponse(responseCode = "404", description = "Nenhuma sala encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<RoomResponseDTO>> getAllRooms(int page, int size, AuthenticatedUser user);

    @Operation(summary = "Atualizar sala", description = "Atualiza uma sala existente")
    @ApiResponse(responseCode = "200", description = "Sala atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<RoomResponseDTO> updateRoom(
            Long id, RoomRequestDTO roomRequestDTO, AuthenticatedUser user);

    @Operation(summary = "Deletar sala", description = "Inativa (soft delete) uma sala existente")
    @ApiResponse(responseCode = "204", description = "Sala inativada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> deleteRoom(Long id, AuthenticatedUser user);
}
