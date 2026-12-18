package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.MovieSessionControllerDoc;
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
public class MovieSessionController implements MovieSessionControllerDoc {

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

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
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

    @Override
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/sessions/{sessionId}")
    public ResponseEntity<MovieSessionResponseDTO> getMovieSessionById(
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(getMovieSessionByIdUseCase.execute(sessionId));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/sessions/{sessionId}/seats")
    public ResponseEntity<List<SeatDTO>> getAvailableSeats(@PathVariable Long sessionId) {
        return ResponseEntity.ok(getAvailableSeatsUseCase.execute(sessionId));
    }

    @Override
    @GetMapping("/api/exhibitions/{exhibitionId}/sessions")
    public ResponseEntity<ExhibitionSessionsResponseDTO> getSessionsByExhibition(
            @PathVariable Long exhibitionId) {
        return ResponseEntity.ok(getExhibitionSessionsUseCase.execute(exhibitionId));
    }

    @Override
    @GetMapping("/api/sessions/{sessionId}/ticket-types")
    public ResponseEntity<List<TicketTypeDTO>> getTicketTypes(@PathVariable Long sessionId) {
        return ResponseEntity.ok(getSessionTicketTypesUseCase.execute(sessionId));
    }
}
