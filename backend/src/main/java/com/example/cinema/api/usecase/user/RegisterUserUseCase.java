package com.example.cinema.api.usecase.user;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.UserRole;
import com.example.cinema.api.domain.user.event.UserCreatedEvent;
import com.example.cinema.api.domain.user.exception.UserAlreadyExistsException;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.security.TokenProvider;
import com.example.cinema.api.security.UserSessionStore;
import com.example.cinema.api.service.RegistrationConfirmationService;
import com.example.cinema.api.service.UserService;
import java.time.LocalDate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegisterUserUseCase {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final RegistrationConfirmationService registrationConfirmationService;
    private final TokenProvider tokenProvider;
    private final UserSessionStore userSessionStore;

    public RegisterUserUseCase(
            UserService userService,
            PasswordEncoder passwordEncoder,
            ApplicationEventPublisher eventPublisher,
            RegistrationConfirmationService registrationConfirmationService,
            TokenProvider tokenProvider,
            UserSessionStore userSessionStore) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.registrationConfirmationService = registrationConfirmationService;
        this.tokenProvider = tokenProvider;
        this.userSessionStore = userSessionStore;
    }

    @Transactional
    public UserCreatedResponseDTO execute(
            UserRequestDTO data, String deviceId, String userAgent, String ip) {
        String normalizedEmail =
                data.getEmail() != null ? data.getEmail().trim().toLowerCase() : null;
        if (userService.existsByEmail(normalizedEmail)) {
            throw new UserAlreadyExistsException("E-mail já está em uso");
        }

        String encryptedPassword = passwordEncoder.encode(data.getPassword());

        User newUser =
                new User(
                        data.getName(),
                        normalizedEmail,
                        encryptedPassword,
                        data.getPhone(),
                        LocalDate.now(),
                        UserRole.USER);

        User user = userService.save(newUser);

        String verificationCode = registrationConfirmationService.generateCode(user.getId());

        eventPublisher.publishEvent(
                new UserCreatedEvent(
                        user.getId(), user.getName(), user.getEmail(), verificationCode));

        String jwt = tokenProvider.generateToken(user);
        String refreshToken =
                userSessionStore.createUserSession(user.getId(), deviceId, userAgent, ip);

        return new UserCreatedResponseDTO(
                user.getId(), user.getName(), user.getEmail(), user.getRole(), jwt, refreshToken);
    }
}
