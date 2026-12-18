package com.example.cinema.api.usecase.auth;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.login.TokenRefreshResponseDTO;
import com.example.cinema.api.dto.login.UserLoginDTO;
import com.example.cinema.api.security.TokenProvider;
import com.example.cinema.api.security.UserSessionStore;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class LoginUseCase {

    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;
    private final UserSessionStore userSessionStore;

    public LoginUseCase(
            AuthenticationManager authenticationManager,
            TokenProvider tokenProvider,
            UserSessionStore userSessionStore) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userSessionStore = userSessionStore;
    }

    public TokenRefreshResponseDTO execute(
            UserLoginDTO data, String deviceId, String userAgent, String ip) {
        String normalizedEmail =
                data.getEmail() != null ? data.getEmail().trim().toLowerCase() : null;
        var auth =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                normalizedEmail, data.getPassword()));

        var user = (User) auth.getPrincipal();

        String jwt = tokenProvider.generateToken(user);
        String refreshToken =
                userSessionStore.createUserSession(user.getId(), deviceId, userAgent, ip);

        return new TokenRefreshResponseDTO(jwt, refreshToken);
    }
}
