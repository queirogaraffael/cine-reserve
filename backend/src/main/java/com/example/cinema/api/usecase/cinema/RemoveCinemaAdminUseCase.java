package com.example.cinema.api.usecase.cinema;

import com.example.cinema.api.domain.cinema.exception.UserDoesNotBelongToCinemaException;
import com.example.cinema.api.domain.cinema.exception.UserIsNotCinemaAdminException;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.UserRole;
import com.example.cinema.api.service.CinemaAdminService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RemoveCinemaAdminUseCase {

    private final CinemaAdminService cinemaAdminService;

    public RemoveCinemaAdminUseCase(CinemaAdminService cinemaAdminService) {
        this.cinemaAdminService = cinemaAdminService;
    }

    @Transactional
    public void execute(Long cinemaId, UUID userId) {
        User user = cinemaAdminService.findUserByIdOrThrow(userId);

        if (user.getCinema() == null || !user.getCinema().getId().equals(cinemaId)) {
            throw new UserDoesNotBelongToCinemaException("O usuário não pertence a este cinema.");
        }

        if (user.getRole() != UserRole.CINEMA_ADMIN) {
            throw new UserIsNotCinemaAdminException("O usuário não é um CINEMA_ADMIN.");
        }

        user.deactivate();
        user.removeAdminPrivileges();
        cinemaAdminService.saveUser(user);
    }
}
