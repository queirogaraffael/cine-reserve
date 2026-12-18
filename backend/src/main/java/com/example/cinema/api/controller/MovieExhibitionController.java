package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.MovieExhibitionControllerDoc;
import com.example.cinema.api.dto.movie.MovieExhibitionCardDTO;
import com.example.cinema.api.dto.movie.MovieExhibitionRequestDTO;
import com.example.cinema.api.dto.movie.MovieListingFilterDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.exhibition.ActivateMovieExhibitionUseCase;
import com.example.cinema.api.usecase.exhibition.CreateMovieExhibitionUseCase;
import com.example.cinema.api.usecase.exhibition.DeactivateMovieExhibitionUseCase;
import com.example.cinema.api.usecase.exhibition.GetMovieExhibitionByIdUseCase;
import com.example.cinema.api.usecase.exhibition.ListMovieExhibitionsUseCase;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MovieExhibitionController implements MovieExhibitionControllerDoc {

    private final ListMovieExhibitionsUseCase listMovieExhibitionsUseCase;
    private final CreateMovieExhibitionUseCase createMovieExhibitionUseCase;
    private final GetMovieExhibitionByIdUseCase getMovieExhibitionByIdUseCase;
    private final ActivateMovieExhibitionUseCase activateMovieExhibitionUseCase;
    private final DeactivateMovieExhibitionUseCase deactivateMovieExhibitionUseCase;

    public MovieExhibitionController(
            ListMovieExhibitionsUseCase listMovieExhibitionsUseCase,
            CreateMovieExhibitionUseCase createMovieExhibitionUseCase,
            GetMovieExhibitionByIdUseCase getMovieExhibitionByIdUseCase,
            ActivateMovieExhibitionUseCase activateMovieExhibitionUseCase,
            DeactivateMovieExhibitionUseCase deactivateMovieExhibitionUseCase) {
        this.listMovieExhibitionsUseCase = listMovieExhibitionsUseCase;
        this.createMovieExhibitionUseCase = createMovieExhibitionUseCase;
        this.getMovieExhibitionByIdUseCase = getMovieExhibitionByIdUseCase;
        this.activateMovieExhibitionUseCase = activateMovieExhibitionUseCase;
        this.deactivateMovieExhibitionUseCase = deactivateMovieExhibitionUseCase;
    }

    @Override
    @GetMapping("/api/cinemas/{cinemaId}/exhibitions")
    public ResponseEntity<List<MovieExhibitionCardDTO>> listExhibitions(
            @PathVariable Long cinemaId, MovieListingFilterDTO filter) {
        return ResponseEntity.ok(listMovieExhibitionsUseCase.execute(cinemaId, filter));
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @PostMapping("/api/exhibitions")
    public ResponseEntity<MovieExhibitionCardDTO> createExhibition(
            @Valid @RequestBody MovieExhibitionRequestDTO dto,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createMovieExhibitionUseCase.execute(dto, user));
    }

    @Override
    @GetMapping("/api/exhibitions/{id}")
    public ResponseEntity<MovieExhibitionCardDTO> getExhibitionById(@PathVariable Long id) {
        return ResponseEntity.ok(getMovieExhibitionByIdUseCase.execute(id));
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @PatchMapping("/api/exhibitions/{id}/activate")
    public ResponseEntity<Void> activateExhibition(
            @PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        activateMovieExhibitionUseCase.execute(id, user);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @PatchMapping("/api/exhibitions/{id}/deactivate")
    public ResponseEntity<Void> deactivateExhibition(
            @PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        deactivateMovieExhibitionUseCase.execute(id, user);
        return ResponseEntity.noContent().build();
    }
}
