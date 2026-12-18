package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.domain.exception.RefreshTokenInvalidException;
import com.example.cinema.api.dto.login.RefreshTokenDTO;
import com.example.cinema.api.dto.login.TokenResponseDTO;
import com.example.cinema.api.security.TokenProvider;
import com.example.cinema.api.security.UserSessionStore;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenUseCase {

    private final TokenProvider tokenProvider;
    private final UserSessionStore userSessionStore;

    public RefreshTokenUseCase(TokenProvider tokenProvider, UserSessionStore userSessionStore) {
        this.tokenProvider = tokenProvider;
        this.userSessionStore = userSessionStore;
    }

    public TokenResponseDTO execute(RefreshTokenDTO refreshToken) {
        if (!userSessionStore.validateSession(refreshToken.getToken())) {
            throw new RefreshTokenInvalidException("Refresh Token inválido");
        }

        UUID userId = userSessionStore.getUserIdFromSession(refreshToken.getToken());
        String token = tokenProvider.generateJwt(userId);

        return new TokenResponseDTO(token);
    }
}
