package com.example.cinema.api.controller;

import com.example.cinema.api.application.dto.moviesession.ExhibitionSessionsResponseDTO;
import com.example.cinema.api.application.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.application.dto.moviesession.MovieSessionResponseDTO;
import com.example.cinema.api.application.dto.seat.SeatDTO;
import com.example.cinema.api.application.service.MovieSessionService;
import com.example.cinema.api.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Movie Sessions")
public class MovieSessionController {

    private final MovieSessionService movieSessionService;

    public MovieSessionController(MovieSessionService movieSessionService) {
        this.movieSessionService = movieSessionService;
    }

    @Operation(
            summary = "Criar nova sessÃ£o de filme",
            description = "Cria uma nova sessÃ£o de filme")
    @ApiResponse(responseCode = "201", description = "SessÃ£o criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validaÃ§Ã£o")
    @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor | Erro em alguma validaÃ§Ã£o de negÃ³cio")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/api/sessions")
    public ResponseEntity<MovieSessionResponseDTO> createMovieSession(
            @RequestBody @Valid MovieSessionRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser user) {
        MovieSessionResponseDTO movieSessionResponseDTO =
                movieSessionService.createSession(dto, user);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(movieSessionResponseDTO.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(movieSessionResponseDTO);
    }

    @Operation(
            summary = "Buscar sessÃ£o por ID",
            description = "Retorna os detalhes de uma sessÃ£o especÃ­fica pelo seu ID")
    @ApiResponse(responseCode = "200", description = "SessÃ£o encontrada com sucesso")
    @ApiResponse(responseCode = "404", description = "SessÃ£o nÃ£o encontrada")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/api/sessions/{sessionId}")
    public ResponseEntity<MovieSessionResponseDTO> getMovieSessionById(
            @PathVariable Long sessionId) {
        MovieSessionResponseDTO response = movieSessionService.getMovieSessionById(sessionId);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Listar assentos da sessÃ£o",
            description = "Retorna o mapa de assentos para uma sessÃ£o especÃ­fica")
    @ApiResponse(responseCode = "200", description = "Lista de assentos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "SessÃ£o nÃ£o encontrada")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/api/sessions/{sessionId}/seats")
    public ResponseEntity<List<SeatDTO>> getAvailableSeats(@PathVariable Long sessionId) {

        List<SeatDTO> availableSeats = movieSessionService.getAvailableSeats(sessionId);

        return ResponseEntity.ok(availableSeats);
    }

    @Operation(
            summary = "Listar sessÃµes de uma exibiÃ§Ã£o",
            description =
                    "Retorna hoje + próximos 6 dias de sessões agrupadas por data e sala "
                            + "com status de disponibilidade")
    @ApiResponse(responseCode = "200", description = "SessÃµes retornadas com sucesso")
    @ApiResponse(responseCode = "404", description = "ExibiÃ§Ã£o nÃ£o encontrada")
    @GetMapping("/api/exhibitions/{exhibitionId}/sessions")
    public ResponseEntity<ExhibitionSessionsResponseDTO> getSessionsByExhibition(
            @PathVariable Long exhibitionId) {
        return ResponseEntity.ok(movieSessionService.getSessionsByExhibition(exhibitionId));
    }

    @Operation(
            summary = "Listar tipos de ingresso da sessÃ£o",
            description =
                    "Retorna os tipos de ingresso disponÃ­veis com os preÃ§os jÃ¡ calculados considerando promoÃ§Ãµes")
    @ApiResponse(responseCode = "200", description = "Lista de ingressos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "SessÃ£o nÃ£o encontrada")
    @GetMapping("/api/sessions/{sessionId}/ticket-types")
    public ResponseEntity<List<com.example.cinema.api.application.dto.ticket.TicketTypeDTO>>
            getTicketTypes(@PathVariable Long sessionId) {
        return ResponseEntity.ok(movieSessionService.getTicketTypesWithPromotions(sessionId));
    }
}
