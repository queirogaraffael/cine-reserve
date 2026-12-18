package com.example.cinema.api.usecase.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock private UserService userService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private RegistrationConfirmationService registrationConfirmationService;
    @Mock private TokenProvider tokenProvider;
    @Mock private UserSessionStore userSessionStore;

    @InjectMocks private RegisterUserUseCase registerUserUseCase;

    @Test
    void executeShouldThrowWhenEmailAlreadyExists() {
        UserRequestDTO dto =
                new UserRequestDTO(
                        "Raffael", "  Raffael@Example.com ", "senha123456", "11999999999");
        when(userService.existsByEmail("raffael@example.com")).thenReturn(true);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> registerUserUseCase.execute(dto, "dev-1", "UA", "127.0.0.1"));

        verify(userService, never()).save(any());
    }

    @Test
    void executeShouldCreateUserPublishEventAndReturnTokens() {
        UUID userId = UUID.randomUUID();
        UserRequestDTO dto =
                new UserRequestDTO(
                        "Raffael", "  Raffael@Example.com ", "senha123456", "11999999999");
        User savedUser = mock(User.class);
        when(savedUser.getId()).thenReturn(userId);
        when(savedUser.getName()).thenReturn("Raffael");
        when(savedUser.getEmail()).thenReturn("raffael@example.com");
        when(savedUser.getRole()).thenReturn(UserRole.USER);

        when(userService.existsByEmail("raffael@example.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123456")).thenReturn("encoded-pass");
        when(userService.save(any(User.class))).thenReturn(savedUser);
        when(registrationConfirmationService.generateCode(userId)).thenReturn("123456");
        when(tokenProvider.generateToken(savedUser)).thenReturn("jwt-token");
        when(userSessionStore.createUserSession(userId, "dev-1", "UA", "127.0.0.1"))
                .thenReturn("refresh-token");

        UserCreatedResponseDTO result =
                registerUserUseCase.execute(dto, "dev-1", "UA", "127.0.0.1");

        assertEquals(userId, result.getId());
        assertEquals("raffael@example.com", result.getEmail());
        assertEquals("jwt-token", result.getAccessToken());
        assertEquals("refresh-token", result.getRefreshToken());
        verify(eventPublisher).publishEvent(any(UserCreatedEvent.class));
    }
}
