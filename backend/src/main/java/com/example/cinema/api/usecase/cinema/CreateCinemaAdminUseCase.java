package com.example.cinema.api.usecase.cinema;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.UserRole;
import com.example.cinema.api.domain.user.exception.UserAlreadyExistsException;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.service.CinemaAdminService;
import com.example.cinema.api.service.CinemaService;
import java.time.LocalDate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateCinemaAdminUseCase {

    private final CinemaService cinemaService;
    private final CinemaAdminService cinemaAdminService;
    private final PasswordEncoder passwordEncoder;

    public CreateCinemaAdminUseCase(
            CinemaService cinemaService,
            CinemaAdminService cinemaAdminService,
            PasswordEncoder passwordEncoder) {
        this.cinemaService = cinemaService;
        this.cinemaAdminService = cinemaAdminService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserCreatedResponseDTO execute(Long cinemaId, UserRequestDTO request) {
        Cinema cinema = cinemaService.findByIdOrThrow(cinemaId);

        if (cinemaAdminService.existsUserByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("E-mail já está em uso.");
        }

        User admin =
                new User(
                        request.getName(),
                        request.getEmail(),
                        passwordEncoder.encode(request.getPassword()),
                        request.getPhone(),
                        LocalDate.now(),
                        UserRole.CINEMA_ADMIN);
        admin.setCinema(cinema);
        admin.markEmailAsConfirmed();

        cinemaAdminService.saveUser(admin);

        return new UserCreatedResponseDTO(
                admin.getId(), admin.getName(), admin.getEmail(), admin.getRole(), null, null);
    }
}
