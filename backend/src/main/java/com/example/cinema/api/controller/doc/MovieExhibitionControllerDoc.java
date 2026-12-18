package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.movie.MovieExhibitionCardDTO;
import com.example.cinema.api.dto.movie.MovieExhibitionRequestDTO;
import com.example.cinema.api.dto.movie.MovieListingFilterDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

@Tag(name = "Exhibitions")
public interface MovieExhibitionControllerDoc {

    @Operation(summary = "Listar exibições de um cinema")
    @ApiResponse(responseCode = "200", description = "Exibições retornadas com sucesso")
    ResponseEntity<List<MovieExhibitionCardDTO>> listExhibitions(
            Long cinemaId, MovieListingFilterDTO filter);

    @Operation(summary = "Criar nova exibição de filme")
    @ApiResponse(responseCode = "201", description = "Exibição criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieExhibitionCardDTO> createExhibition(
            MovieExhibitionRequestDTO dto, AuthenticatedUser user);

    @Operation(summary = "Buscar exibição por ID")
    @ApiResponse(responseCode = "200", description = "Exibição encontrada")
    @ApiResponse(responseCode = "404", description = "Exibição não encontrada")
    ResponseEntity<MovieExhibitionCardDTO> getExhibitionById(Long id);

    @Operation(summary = "Ativar exibição")
    @ApiResponse(responseCode = "204", description = "Exibição ativada com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @ApiResponse(responseCode = "404", description = "Exibição não encontrada")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> activateExhibition(Long id, AuthenticatedUser user);

    @Operation(summary = "Desativar exibição")
    @ApiResponse(responseCode = "204", description = "Exibição desativada com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @ApiResponse(responseCode = "404", description = "Exibição não encontrada")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> deactivateExhibition(Long id, AuthenticatedUser user);
}
