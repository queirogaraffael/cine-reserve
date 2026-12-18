package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.LoginControllerDoc;
import com.example.cinema.api.dto.login.RefreshTokenDTO;
import com.example.cinema.api.dto.login.TokenRefreshResponseDTO;
import com.example.cinema.api.dto.login.TokenResponseDTO;
import com.example.cinema.api.dto.login.UserLoginDTO;
import com.example.cinema.api.dto.login.UserSessionDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.auth.GetActiveSessionsUseCase;
import com.example.cinema.api.usecase.auth.LoginUseCase;
import com.example.cinema.api.usecase.auth.LogoutAllSessionsUseCase;
import com.example.cinema.api.usecase.auth.LogoutUseCase;
import com.example.cinema.api.usecase.auth.RefreshTokenUseCase;
import com.example.cinema.api.usecase.auth.RotateRefreshTokenUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class LoginController implements LoginControllerDoc {

    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final RotateRefreshTokenUseCase rotateRefreshTokenUseCase;
    private final GetActiveSessionsUseCase getActiveSessionsUseCase;
    private final LogoutAllSessionsUseCase logoutAllSessionsUseCase;
    private final LogoutUseCase logoutUseCase;

    public LoginController(
            LoginUseCase loginUseCase,
            RefreshTokenUseCase refreshTokenUseCase,
            RotateRefreshTokenUseCase rotateRefreshTokenUseCase,
            GetActiveSessionsUseCase getActiveSessionsUseCase,
            LogoutAllSessionsUseCase logoutAllSessionsUseCase,
            LogoutUseCase logoutUseCase) {
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.rotateRefreshTokenUseCase = rotateRefreshTokenUseCase;
        this.getActiveSessionsUseCase = getActiveSessionsUseCase;
        this.logoutAllSessionsUseCase = logoutAllSessionsUseCase;
        this.logoutUseCase = logoutUseCase;
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<TokenRefreshResponseDTO> login(
            @RequestBody @Valid UserLoginDTO data, HttpServletRequest request) {
        String deviceId = request.getHeader("X-Device-Id");
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();

        return ResponseEntity.ok(loginUseCase.execute(data, deviceId, userAgent, ip));
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(
            @RequestBody @Valid RefreshTokenDTO refreshToken) {
        return ResponseEntity.ok(refreshTokenUseCase.execute(refreshToken));
    }

    @Override
    @PostMapping("/refresh/rotate")
    public ResponseEntity<TokenRefreshResponseDTO> rotateRefreshToken(
            @RequestBody @Valid RefreshTokenDTO refreshToken) {
        return ResponseEntity.ok(rotateRefreshTokenUseCase.execute(refreshToken.getToken()));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/sessions")
    public ResponseEntity<Set<UserSessionDTO>> getSessions(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(getActiveSessionsUseCase.execute(principal.getId()));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout/all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal AuthenticatedUser principal) {
        logoutAllSessionsUseCase.execute(principal.getId());
        return ResponseEntity.noContent().build();
    }

    @Override
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid RefreshTokenDTO refreshToken) {
        logoutUseCase.execute(refreshToken);
        return ResponseEntity.noContent().build();
    }
}
