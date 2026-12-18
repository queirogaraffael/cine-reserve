package com.example.cinema.api.usecase.registration;

import com.example.cinema.api.domain.registration.event.EmailVerificationEvent;
import com.example.cinema.api.domain.registration.exception.EmailAlreadyConfirmedException;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.service.RegistrationConfirmationService;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ResendConfirmationUseCase {

    private final UserService userService;
    private final RegistrationConfirmationService confirmationService;
    private final ApplicationEventPublisher eventPublisher;

    public ResendConfirmationUseCase(
            UserService userService,
            RegistrationConfirmationService confirmationService,
            ApplicationEventPublisher eventPublisher) {
        this.userService = userService;
        this.confirmationService = confirmationService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(UUID userId) {
        User user = userService.findByIdOrThrow(userId, "Usuário não encontrado.");

        if (user.isEmailConfirmed()) {
            throw new EmailAlreadyConfirmedException("O e-mail deste usuário já foi confirmado.");
        }

        String code = confirmationService.generateCode(userId);

        eventPublisher.publishEvent(
                new EmailVerificationEvent(user.getId(), user.getEmail(), user.getName(), code));
    }
}
