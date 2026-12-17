package com.example.cinema.api.usecase.cinema;

import com.example.cinema.api.domain.cinema.exception.CinemaNotFoundException;
import com.example.cinema.api.dto.user.CinemaAdminResponseDTO;
import com.example.cinema.api.service.CinemaAdminService;
import com.example.cinema.api.service.CinemaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListCinemaAdminsUseCase {

    private final CinemaService cinemaService;
    private final CinemaAdminService cinemaAdminService;

    public ListCinemaAdminsUseCase(
            CinemaService cinemaService, CinemaAdminService cinemaAdminService) {
        this.cinemaService = cinemaService;
        this.cinemaAdminService = cinemaAdminService;
    }

    @Transactional(readOnly = true)
    public Page<CinemaAdminResponseDTO> execute(Long cinemaId, Pageable pageable) {
        if (!cinemaService.existsById(cinemaId)) {
            throw new CinemaNotFoundException("Cinema não encontrado");
        }
        return cinemaAdminService
                .findAdminsByCinemaId(cinemaId, pageable)
                .map(
                        user ->
                                new CinemaAdminResponseDTO(
                                        user.getId(),
                                        user.getName(),
                                        user.getEmail(),
                                        user.getPhone()));
    }
}
