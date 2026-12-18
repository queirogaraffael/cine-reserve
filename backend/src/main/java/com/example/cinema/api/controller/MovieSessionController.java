package com.example.cinema.api.controller;

import com.example.cinema.api.dto.moviesession.ExhibitionSessionsResponseDTO;
import com.example.cinema.api.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.dto.moviesession.MovieSessionResponseDTO;
import com.example.cinema.api.dto.seat.SeatDTO;
import com.example.cinema.api.dto.ticket.TicketTypeDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.moviesession.CreateMovieSessionUseCase;
import com.example.cinema.api.usecase.moviesession.GetAvailableSeatsUseCase;
import com.example.cinema.api.usecase.moviesession.GetExhibitionSessionsUseCase;
import com.example.cinema.api.usecase.moviesession.GetMovieSessionByIdUseCase;
import com.example.cinema.api.usecase.moviesession.GetSessionTicketTypesUseCase;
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

    private final CreateMovieSessionUseCase createMovieSessionUseCase;
    private final GetMovieSessionByIdUseCase getMovieSessionByIdUseCase;
    private final GetAvailableSeatsUseCase getAvailableSeatsUseCase;
    private final GetExhibitionSessionsUseCase getExhibitionSessionsUseCase;
    private final GetSessionTicketTypesUseCase getSessionTicketTypesUseCase;

    public MovieSessionController(
            CreateMovieSessionUseCase createMovieSessionUseCase,
            GetMovieSessionByIdUseCase getMovieSessionByIdUseCase,
            GetAvailableSeatsUseCase getAvailableSeatsUseCase,
            GetExhibitionSessionsUseCase getExhibitionSessionsUseCase,
            GetSessionTicketTypesUseCase getSessionTicketTypesUseCase) {
        this.createMovieSessionUseCase = createMovieSessionUseCase;
        this.getMovieSessionByIdUseCase = getMovieSessionByIdUseCase;
        this.getAvailableSeatsUseCase = getAvailableSeatsUseCase;
        this.getExhibitionSessionsUseCase = getExhibitionSessionsUseCase;
        this.getSessionTicketTypesUseCase = getSessionTicketTypesUseCase;
    }

    @Operation(
            summary = "Criar nova sessão de filme",
            description = "Cria uma nova sessão de filme")
    @ApiResponse(responseCode = "201", description = "Sessão criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor | Erro em alguma validação de negócio")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/api/sessions")
    public ResponseEntity<MovieSessionResponseDTO> createMovieSession(
            @RequestBody @Valid MovieSessionRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser user) {
        MovieSessionResponseDTO movieSessionResponseDTO =
                createMovieSessionUseCase.execute(dto, user);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(movieSessionResponseDTO.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(movieSessionResponseDTO);
    }

    @Operation(
            summary = "Buscar sessão por ID",
            description = "Retorna os detalhes de uma sessão específica pelo seu ID")
    @ApiResponse(responseCode = "200", description = "Sessão encontrada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/api/sessions/{sessionId}")
    public ResponseEntity<MovieSessionResponseDTO> getMovieSessionById(
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(getMovieSessionByIdUseCase.execute(sessionId));
    }

    @Operation(
            summary = "Listar assentos da sessão",
            description = "Retorna o mapa de assentos para uma sessão específica")
    @ApiResponse(responseCode = "200", description = "Lista de assentos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/api/sessions/{sessionId}/seats")
    public ResponseEntity<List<SeatDTO>> getAvailableSeats(@PathVariable Long sessionId) {
        return ResponseEntity.ok(getAvailableSeatsUseCase.execute(sessionId));
    }

    @Operation(
            summary = "Listar sessões de uma exibição",
            description =
                    "Retorna hoje + próximos 6 dias de sessões agrupadas por data e sala "
                            + "com status de disponibilidade")
    @ApiResponse(responseCode = "200", description = "Sessões retornadas com sucesso")
    @ApiResponse(responseCode = "404", description = "Exibição não encontrada")
    @GetMapping("/api/exhibitions/{exhibitionId}/sessions")
    public ResponseEntity<ExhibitionSessionsResponseDTO> getSessionsByExhibition(
            @PathVariable Long exhibitionId) {
        return ResponseEntity.ok(getExhibitionSessionsUseCase.execute(exhibitionId));
    }

    @Operation(
            summary = "Listar tipos de ingresso da sessão",
            description =
                    "Retorna os tipos de ingresso disponíveis com os preços já calculados "
                            + "considerando promoções")
    @ApiResponse(responseCode = "200", description = "Lista de ingressos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    @GetMapping("/api/sessions/{sessionId}/ticket-types")
    public ResponseEntity<List<TicketTypeDTO>> getTicketTypes(@PathVariable Long sessionId) {
        return ResponseEntity.ok(getSessionTicketTypesUseCase.execute(sessionId));
    }
}
