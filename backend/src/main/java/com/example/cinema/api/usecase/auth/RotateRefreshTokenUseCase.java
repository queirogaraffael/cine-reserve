package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.domain.exception.RefreshTokenInvalidException;
import com.example.cinema.api.dto.login.TokenRefreshResponseDTO;
import com.example.cinema.api.dto.login.UserSessionDTO;
import com.example.cinema.api.security.TokenProvider;
import com.example.cinema.api.security.UserSessionStore;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RotateRefreshTokenUseCase {

    private final TokenProvider tokenProvider;
    private final UserSessionStore userSessionStore;

    public RotateRefreshTokenUseCase(
            TokenProvider tokenProvider, UserSessionStore userSessionStore) {
        this.tokenProvider = tokenProvider;
        this.userSessionStore = userSessionStore;
    }

    public TokenRefreshResponseDTO execute(String oldRefreshToken) {
        UserSessionDTO session = userSessionStore.getSession(oldRefreshToken);

        if (session == null) {
            throw new RefreshTokenInvalidException(
                    "Refresh token inválido, expirado ou reutilizado");
        }

        UUID userId = session.getUserId();

        userSessionStore.invalidateSession(oldRefreshToken);

        String newRefreshToken =
                userSessionStore.createUserSession(
                        userId, session.getDeviceId(), session.getUserAgent(), session.getIp());

        String newAccessToken = tokenProvider.generateJwt(userId);

        return new TokenRefreshResponseDTO(newAccessToken, newRefreshToken);
    }
}
