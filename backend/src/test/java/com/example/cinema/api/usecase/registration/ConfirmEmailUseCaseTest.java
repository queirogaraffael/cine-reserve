package com.example.cinema.api.usecase.registration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.registration.RegistrationConfirmation;
import com.example.cinema.api.domain.registration.exception.ConfirmationExpiredException;
import com.example.cinema.api.domain.registration.exception.InvalidCodeException;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.service.RegistrationConfirmationService;
import com.example.cinema.api.service.UserService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfirmEmailUseCaseTest {

    @Mock private RegistrationConfirmationService confirmationService;
    @Mock private UserService userService;

    @InjectMocks private ConfirmEmailUseCase confirmEmailUseCase;

    @Test
    void executeShouldConfirmEmailWhenCodeIsValid() {
        UUID userId = UUID.randomUUID();
        RegistrationConfirmation confirmation =
                new RegistrationConfirmation(userId, "654321", LocalDateTime.now().plusMinutes(10));
        User user = mock(User.class);

        when(confirmationService.findUnusedByUserIdOrThrow(userId)).thenReturn(confirmation);
        when(userService.findByIdOrThrow(userId, "Usuário não encontrado.")).thenReturn(user);

        confirmEmailUseCase.execute(userId, "654321");

        verify(confirmationService).save(confirmation);
        verify(user).markEmailAsConfirmed();
        verify(userService).save(user);
    }

    @Test
    void executeShouldThrowWhenConfirmationIsExpired() {
        UUID userId = UUID.randomUUID();
        RegistrationConfirmation expired =
                new RegistrationConfirmation(userId, "654321", LocalDateTime.now().minusMinutes(1));

        when(confirmationService.findUnusedByUserIdOrThrow(userId)).thenReturn(expired);

        assertThrows(
                ConfirmationExpiredException.class,
                () -> confirmEmailUseCase.execute(userId, "654321"));

        verify(userService, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void executeShouldThrowWhenCodeDoesNotMatch() {
        UUID userId = UUID.randomUUID();
        RegistrationConfirmation confirmation =
                new RegistrationConfirmation(userId, "654321", LocalDateTime.now().plusMinutes(10));

        when(confirmationService.findUnusedByUserIdOrThrow(userId)).thenReturn(confirmation);

        assertThrows(
                InvalidCodeException.class, () -> confirmEmailUseCase.execute(userId, "000000"));
    }
}
