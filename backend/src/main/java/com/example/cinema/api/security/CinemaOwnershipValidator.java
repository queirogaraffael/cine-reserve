package com.example.cinema.api.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class CinemaOwnershipValidator {

    public void validate(AuthenticatedUser user, Long targetCinemaId) {
        boolean isCinemaAdmin =
                user.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_CINEMA_ADMIN"));

        if (isCinemaAdmin
                && (user.getCinemaId() == null || !user.getCinemaId().equals(targetCinemaId))) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar ou modificar este cinema.");
        }
    }
}
