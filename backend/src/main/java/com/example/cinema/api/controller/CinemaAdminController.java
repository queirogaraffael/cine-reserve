package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.CinemaAdminControllerDoc;
import com.example.cinema.api.dto.user.CinemaAdminResponseDTO;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.usecase.cinema.CreateCinemaAdminUseCase;
import com.example.cinema.api.usecase.cinema.ListCinemaAdminsUseCase;
import com.example.cinema.api.usecase.cinema.RemoveCinemaAdminUseCase;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cinemas/{cinemaId}/admins")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class CinemaAdminController implements CinemaAdminControllerDoc {

    private final CreateCinemaAdminUseCase createCinemaAdminUseCase;
    private final ListCinemaAdminsUseCase listCinemaAdminsUseCase;
    private final RemoveCinemaAdminUseCase removeCinemaAdminUseCase;

    public CinemaAdminController(
            CreateCinemaAdminUseCase createCinemaAdminUseCase,
            ListCinemaAdminsUseCase listCinemaAdminsUseCase,
            RemoveCinemaAdminUseCase removeCinemaAdminUseCase) {
        this.createCinemaAdminUseCase = createCinemaAdminUseCase;
        this.listCinemaAdminsUseCase = listCinemaAdminsUseCase;
        this.removeCinemaAdminUseCase = removeCinemaAdminUseCase;
    }

    @Override
    @PostMapping
    public ResponseEntity<UserCreatedResponseDTO> createCinemaAdmin(
            @PathVariable Long cinemaId, @RequestBody @Valid UserRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createCinemaAdminUseCase.execute(cinemaId, request));
    }

    @Override
    @GetMapping
    public ResponseEntity<Page<CinemaAdminResponseDTO>> listCinemaAdmins(
            @PathVariable Long cinemaId, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(listCinemaAdminsUseCase.execute(cinemaId, pageable));
    }

    @Override
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeCinemaAdmin(
            @PathVariable Long cinemaId, @PathVariable UUID userId) {
        removeCinemaAdminUseCase.execute(cinemaId, userId);
        return ResponseEntity.noContent().build();
    }
}
