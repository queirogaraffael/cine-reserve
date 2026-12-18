package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.genre.GenreRequestDTO;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.dto.genre.GenreUpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

@Tag(name = "Genres")
public interface GenreControllerDoc {

    @Operation(summary = "Criar novo gênero", description = "Cria um novo gênero")
    @ApiResponse(responseCode = "201", description = "Gênero criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<GenreResponseDTO> createGenre(GenreRequestDTO dto);

    @Operation(summary = "Buscar gênero por ID", description = "Retorna um gênero específico")
    @ApiResponse(responseCode = "200", description = "Gênero encontrado")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<GenreResponseDTO> findById(Long id);

    @Operation(
            summary = "Buscar todos os gêneros paginados",
            description = "Retorna uma lista paginada de gêneros")
    @ApiResponse(responseCode = "200", description = "Lista de gêneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<GenreResponseDTO>> findAllPageable(int page, int size);

    @Operation(
            summary = "Buscar gêneros por nome paginados",
            description = "Retorna uma lista paginada de gêneros filtrados pelo nome")
    @ApiResponse(responseCode = "200", description = "Lista de gêneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<GenreResponseDTO>> findByNameContainingIgnoreCase(
            String name, int page, int size);

    @Operation(summary = "Atualizar gênero", description = "Atualiza um gênero existente")
    @ApiResponse(responseCode = "200", description = "Gênero atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "409", description = "Gênero já existe com esse nome")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<GenreResponseDTO> update(Long id, GenreUpdateDTO dto);

    @Operation(
            summary = "Deletar gênero",
            description = "Inativa (soft delete) um gênero existente")
    @ApiResponse(responseCode = "204", description = "Gênero inativado com sucesso")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> delete(Long id);
}
