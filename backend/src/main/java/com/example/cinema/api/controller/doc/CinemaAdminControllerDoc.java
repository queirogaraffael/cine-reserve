package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.user.CinemaAdminResponseDTO;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Cinema Admins")
@SecurityRequirement(name = "Bearer Authentication")
public interface CinemaAdminControllerDoc {

    @Operation(summary = "Criar administrador de cinema")
    @ApiResponse(responseCode = "201", description = "Administrador criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    ResponseEntity<UserCreatedResponseDTO> createCinemaAdmin(Long cinemaId, UserRequestDTO request);

    @Operation(summary = "Listar administradores de um cinema")
    @ApiResponse(responseCode = "200", description = "Lista de administradores obtida com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    ResponseEntity<Page<CinemaAdminResponseDTO>> listCinemaAdmins(Long cinemaId, Pageable pageable);

    @Operation(summary = "Remover administrador de um cinema")
    @ApiResponse(responseCode = "204", description = "Administrador removido com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @ApiResponse(responseCode = "404", description = "Administrador não encontrado")
    ResponseEntity<Void> removeCinemaAdmin(Long cinemaId, UUID userId);
}
