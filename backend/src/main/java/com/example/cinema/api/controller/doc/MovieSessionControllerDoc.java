package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.moviesession.ExhibitionSessionsResponseDTO;
import com.example.cinema.api.dto.moviesession.MovieSessionRequestDTO;
import com.example.cinema.api.dto.moviesession.MovieSessionResponseDTO;
import com.example.cinema.api.dto.seat.SeatDTO;
import com.example.cinema.api.dto.ticket.TicketTypeDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

@Tag(name = "Movie Sessions")
public interface MovieSessionControllerDoc {

    @Operation(
            summary = "Criar nova sessão de filme",
            description = "Cria uma nova sessão de filme")
    @ApiResponse(responseCode = "201", description = "Sessão criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor | Erro em alguma validação de negócio")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieSessionResponseDTO> createMovieSession(
            MovieSessionRequestDTO dto, AuthenticatedUser user);

    @Operation(
            summary = "Buscar sessão por ID",
            description = "Retorna os detalhes de uma sessão específica pelo seu ID")
    @ApiResponse(responseCode = "200", description = "Sessão encontrada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieSessionResponseDTO> getMovieSessionById(Long sessionId);

    @Operation(
            summary = "Listar assentos da sessão",
            description = "Retorna o mapa de assentos para uma sessão específica")
    @ApiResponse(responseCode = "200", description = "Lista de assentos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<List<SeatDTO>> getAvailableSeats(Long sessionId);

    @Operation(
            summary = "Listar sessões de uma exibição",
            description =
                    "Retorna hoje + próximos 6 dias de sessões agrupadas por data e sala "
                            + "com status de disponibilidade")
    @ApiResponse(responseCode = "200", description = "Sessões retornadas com sucesso")
    @ApiResponse(responseCode = "404", description = "Exibição não encontrada")
    ResponseEntity<ExhibitionSessionsResponseDTO> getSessionsByExhibition(Long exhibitionId);

    @Operation(
            summary = "Listar tipos de ingresso da sessão",
            description =
                    "Retorna os tipos de ingresso disponíveis com os preços já calculados "
                            + "considerando promoções")
    @ApiResponse(responseCode = "200", description = "Lista de ingressos retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    ResponseEntity<List<TicketTypeDTO>> getTicketTypes(Long sessionId);
}
