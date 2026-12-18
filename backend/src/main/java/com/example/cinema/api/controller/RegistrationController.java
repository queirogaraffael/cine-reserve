package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.RegistrationControllerDoc;
import com.example.cinema.api.dto.user.ConfirmEmailDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.registration.ConfirmEmailUseCase;
import com.example.cinema.api.usecase.registration.ResendConfirmationUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me/email-verification")
public class RegistrationController implements RegistrationControllerDoc {

    private final ConfirmEmailUseCase confirmEmailUseCase;
    private final ResendConfirmationUseCase resendConfirmationUseCase;

    public RegistrationController(
            ConfirmEmailUseCase confirmEmailUseCase,
            ResendConfirmationUseCase resendConfirmationUseCase) {
        this.confirmEmailUseCase = confirmEmailUseCase;
        this.resendConfirmationUseCase = resendConfirmationUseCase;
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<Void> confirmEmail(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody @Valid ConfirmEmailDTO data) {
        confirmEmailUseCase.execute(principal.getId(), data.getToken());
        return ResponseEntity.ok().build();
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/resend")
    public ResponseEntity<Void> resendCode(@AuthenticationPrincipal AuthenticatedUser principal) {
        resendConfirmationUseCase.execute(principal.getId());
        return ResponseEntity.ok().build();
    }
}
