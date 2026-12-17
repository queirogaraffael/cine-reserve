package com.example.cinema.api.controller;

import com.example.cinema.api.dto.room.RoomRequestDTO;
import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.room.CreateRoomUseCase;
import com.example.cinema.api.usecase.room.DeleteRoomUseCase;
import com.example.cinema.api.usecase.room.GetRoomByIdUseCase;
import com.example.cinema.api.usecase.room.ListRoomsUseCase;
import com.example.cinema.api.usecase.room.UpdateRoomUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Rooms")
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final CreateRoomUseCase createRoomUseCase;
    private final GetRoomByIdUseCase getRoomByIdUseCase;
    private final ListRoomsUseCase listRoomsUseCase;
    private final UpdateRoomUseCase updateRoomUseCase;
    private final DeleteRoomUseCase deleteRoomUseCase;
    private final CacheControl shortCachePrivate;
    private final CacheControl noCachePrivate;

    public RoomController(
            CreateRoomUseCase createRoomUseCase,
            GetRoomByIdUseCase getRoomByIdUseCase,
            ListRoomsUseCase listRoomsUseCase,
            UpdateRoomUseCase updateRoomUseCase,
            DeleteRoomUseCase deleteRoomUseCase,
            @Qualifier("shortCachePrivate") CacheControl shortCachePrivate,
            @Qualifier("noCachePrivate") CacheControl noCachePrivate) {
        this.createRoomUseCase = createRoomUseCase;
        this.getRoomByIdUseCase = getRoomByIdUseCase;
        this.listRoomsUseCase = listRoomsUseCase;
        this.updateRoomUseCase = updateRoomUseCase;
        this.deleteRoomUseCase = deleteRoomUseCase;
        this.shortCachePrivate = shortCachePrivate;
        this.noCachePrivate = noCachePrivate;
    }

    @Operation(summary = "Criar nova sala", description = "Cria uma nova sala")
    @ApiResponse(responseCode = "201", description = "Sala criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping()
    public ResponseEntity<RoomResponseDTO> createRoom(
            @RequestBody @Valid RoomRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser user) {
        RoomResponseDTO createdRoom = createRoomUseCase.execute(dto, user);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdRoom.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(createdRoom);
    }

    @Operation(summary = "Buscar sala por ID", description = "Busca uma sala pelo ID")
    @ApiResponse(responseCode = "200", description = "Sala encontrada")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> getRoomById(@PathVariable Long id) {
        return ResponseEntity.ok()
                .cacheControl(shortCachePrivate)
                .body(getRoomByIdUseCase.execute(id));
    }

    @Operation(
            summary = "Busca paginada de todas as salas",
            description = "Busca todas as salas com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de salas encontrada")
    @ApiResponse(responseCode = "404", description = "Nenhuma sala encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping()
    public ResponseEntity<Page<RoomResponseDTO>> getAllRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal AuthenticatedUser user) {
        Page<RoomResponseDTO> rooms = listRoomsUseCase.execute(page, size, user);

        return ResponseEntity.ok().cacheControl(noCachePrivate).body(rooms);
    }

    @Operation(summary = "Atualizar sala", description = "Atualiza uma sala existente")
    @ApiResponse(responseCode = "200", description = "Sala atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> updateRoom(
            @PathVariable Long id,
            @RequestBody RoomRequestDTO roomRequestDTO,
            @AuthenticationPrincipal AuthenticatedUser user) {
        RoomResponseDTO updatedRoom = updateRoomUseCase.execute(id, roomRequestDTO, user);
        return ResponseEntity.ok(updatedRoom);
    }

    @Operation(summary = "Deletar sala", description = "Inativa (soft delete) uma sala existente")
    @ApiResponse(responseCode = "204", description = "Sala inativada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(
            @PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        deleteRoomUseCase.execute(id, user);
        return ResponseEntity.noContent().build();
    }
}
