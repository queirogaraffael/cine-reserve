package com.example.cinema.api.controller;

import com.example.cinema.api.dto.user.ChangePasswordData;
import com.example.cinema.api.dto.user.UserAddressUpdateDTO;
import com.example.cinema.api.dto.user.UserContextDTO;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserProfileUpdateDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.user.ChangePasswordUseCase;
import com.example.cinema.api.usecase.user.GetUserProfileUseCase;
import com.example.cinema.api.usecase.user.RegisterUserUseCase;
import com.example.cinema.api.usecase.user.UpdateUserAddressUseCase;
import com.example.cinema.api.usecase.user.UpdateUserProfileUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Users")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final RegisterUserUseCase registerUserUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final UpdateUserAddressUseCase updateUserAddressUseCase;
    private final GetUserProfileUseCase getUserProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    public UserController(
            RegisterUserUseCase registerUserUseCase,
            UpdateUserProfileUseCase updateUserProfileUseCase,
            UpdateUserAddressUseCase updateUserAddressUseCase,
            GetUserProfileUseCase getUserProfileUseCase,
            ChangePasswordUseCase changePasswordUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.updateUserAddressUseCase = updateUserAddressUseCase;
        this.getUserProfileUseCase = getUserProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
    }

    @Operation(summary = "Criar um novo usuÃ¡rio (Etapa 1)")
    @ApiResponse(
            responseCode = "201",
            description = "UsuÃ¡rio criado com sucesso e tokens retornados")
    @ApiResponse(responseCode = "400", description = "Dados invÃ¡lidos")
    @ApiResponse(responseCode = "409", description = "E-mail jÃ¡ existe")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping()
    public ResponseEntity<UserCreatedResponseDTO> register(
            @RequestBody @Valid UserRequestDTO data, HttpServletRequest request) {
        String deviceId = request.getHeader("X-Device-Id");
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();

        UserCreatedResponseDTO createdUser =
                registerUserUseCase.execute(data, deviceId, userAgent, ip);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdUser.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(createdUser);
    }

    @Operation(summary = "Atualizar perfil complementar do usuÃ¡rio (Etapa 2)")
    @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados invÃ¡lidos")
    @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/me")
    public ResponseEntity<UserContextDTO> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody @Valid UserProfileUpdateDTO data) {
        return ResponseEntity.ok(updateUserProfileUseCase.execute(principal.getId(), data));
    }

    @Operation(summary = "Atualizar endereÃ§o do usuÃ¡rio (Etapa 2)")
    @ApiResponse(responseCode = "200", description = "EndereÃ§o atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados invÃ¡lidos")
    @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/me/address")
    public ResponseEntity<UserContextDTO> updateAddress(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody @Valid UserAddressUpdateDTO data) {
        return ResponseEntity.ok(updateUserAddressUseCase.execute(principal.getId(), data));
    }

    @Operation(summary = "Obter informaÃ§Ãµes do usuÃ¡rio autenticado")
    @ApiResponse(
            responseCode = "200",
            description = "InformaÃ§Ãµes do usuÃ¡rio obtidas com sucesso")
    @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/me")
    public ResponseEntity<UserContextDTO> getUserProfile(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(getUserProfileUseCase.execute(principal.getId()));
    }

    @Operation(summary = "Alterar a senha do usuÃ¡rio autenticado")
    @ApiResponse(responseCode = "204", description = "Senha alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados invÃ¡lidos")
    @ApiResponse(responseCode = "401", description = "UsuÃ¡rio nÃ£o autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody @Valid ChangePasswordData data) {
        changePasswordUseCase.execute(principal.getId(), data);
        return ResponseEntity.noContent().build();
    }
}
