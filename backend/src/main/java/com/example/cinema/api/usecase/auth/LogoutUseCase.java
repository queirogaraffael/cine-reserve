package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.dto.login.RefreshTokenDTO;
import com.example.cinema.api.security.UserSessionStore;
import org.springframework.stereotype.Component;

@Component
public class LogoutUseCase {

    private final UserSessionStore userSessionStore;

    public LogoutUseCase(UserSessionStore userSessionStore) {
        this.userSessionStore = userSessionStore;
    }

    public void execute(RefreshTokenDTO refreshToken) {
        userSessionStore.invalidateSession(refreshToken.getToken());
    }
}
