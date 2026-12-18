package com.example.cinema.api.usecase.registration;

import com.example.cinema.api.domain.registration.RegistrationConfirmation;
import com.example.cinema.api.domain.registration.exception.ConfirmationExpiredException;
import com.example.cinema.api.domain.registration.exception.InvalidCodeException;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.service.RegistrationConfirmationService;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConfirmEmailUseCase {

    private final RegistrationConfirmationService confirmationService;
    private final UserService userService;

    public ConfirmEmailUseCase(
            RegistrationConfirmationService confirmationService, UserService userService) {
        this.confirmationService = confirmationService;
        this.userService = userService;
    }

    @Transactional
    public void execute(UUID userId, String code) {
        RegistrationConfirmation confirmation =
                confirmationService.findUnusedByUserIdOrThrow(userId);

        if (confirmation.isExpired()) {
            throw new ConfirmationExpiredException("O código de verificação expirou.");
        }

        if (!confirmation.getCode().equals(code)) {
            throw new InvalidCodeException("O código de verificação é inválido.");
        }

        confirmation.markAsUsed();
        confirmationService.save(confirmation);

        User user = userService.findByIdOrThrow(userId, "Usuário não encontrado.");
        user.markEmailAsConfirmed();
        userService.save(user);
    }
}
