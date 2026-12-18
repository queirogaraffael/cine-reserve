package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.dto.login.UserSessionDTO;
import com.example.cinema.api.security.UserSessionStore;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class GetActiveSessionsUseCase {

    private final UserSessionStore userSessionStore;

    public GetActiveSessionsUseCase(UserSessionStore userSessionStore) {
        this.userSessionStore = userSessionStore;
    }

    public Set<UserSessionDTO> execute(UUID userId) {
        Set<String> validSessions = userSessionStore.getValidSessions(userId);
        Set<UserSessionDTO> sessions = new HashSet<>();

        for (String hashedToken : validSessions) {
            UserSessionDTO session = userSessionStore.getSession(hashedToken);
            if (session != null) {
                sessions.add(session);
            }
        }
        return sessions;
    }
}
