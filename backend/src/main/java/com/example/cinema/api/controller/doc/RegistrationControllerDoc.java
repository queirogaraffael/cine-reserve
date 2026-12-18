package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.user.ConfirmEmailDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Verification")
public interface RegistrationControllerDoc {

    @Operation(summary = "Confirm e-mail with 6-digit code")
    @ApiResponse(responseCode = "200", description = "E-mail confirmed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid or expired code")
    @ApiResponse(responseCode = "401", description = "User not authenticated")
    @ApiResponse(responseCode = "404", description = "Confirmation not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> confirmEmail(AuthenticatedUser principal, ConfirmEmailDTO data);

    @Operation(summary = "Resend verification code to e-mail")
    @ApiResponse(responseCode = "200", description = "Code resent successfully")
    @ApiResponse(responseCode = "400", description = "E-mail already confirmed")
    @ApiResponse(responseCode = "401", description = "User not authenticated")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> resendCode(AuthenticatedUser principal);
}
