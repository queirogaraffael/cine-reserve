package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.security.UserSessionStore;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class LogoutAllSessionsUseCase {

    private final UserSessionStore userSessionStore;

    public LogoutAllSessionsUseCase(UserSessionStore userSessionStore) {
        this.userSessionStore = userSessionStore;
    }

    public void execute(UUID userId) {
        userSessionStore.invalidateAllUserSessions(userId);
    }
}
