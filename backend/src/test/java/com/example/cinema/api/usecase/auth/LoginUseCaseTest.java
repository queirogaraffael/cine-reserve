package com.example.cinema.api.usecase.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.login.TokenRefreshResponseDTO;
import com.example.cinema.api.dto.login.UserLoginDTO;
import com.example.cinema.api.security.TokenProvider;
import com.example.cinema.api.security.UserSessionStore;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private TokenProvider tokenProvider;
    @Mock private UserSessionStore userSessionStore;

    @InjectMocks private LoginUseCase loginUseCase;

    @Test
    void executeShouldNormalizeEmailAuthenticateAndReturnTokens() {
        UUID userId = UUID.randomUUID();
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");
        when(userSessionStore.createUserSession(userId, "dev-1", "Mozilla", "127.0.0.1"))
                .thenReturn("refresh-token");

        UserLoginDTO dto = new UserLoginDTO("  User@Example.COM ", "secret123");
        TokenRefreshResponseDTO response =
                loginUseCase.execute(dto, "dev-1", "Mozilla", "127.0.0.1");

        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertEquals("user@example.com", captor.getValue().getPrincipal());
        assertEquals("secret123", captor.getValue().getCredentials());
    }
}
