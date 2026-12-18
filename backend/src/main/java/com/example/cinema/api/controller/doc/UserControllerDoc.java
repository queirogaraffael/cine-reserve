package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.user.ChangePasswordData;
import com.example.cinema.api.dto.user.UserAddressUpdateDTO;
import com.example.cinema.api.dto.user.UserContextDTO;
import com.example.cinema.api.dto.user.UserCreatedResponseDTO;
import com.example.cinema.api.dto.user.UserProfileUpdateDTO;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

@Tag(name = "Users")
public interface UserControllerDoc {

    @Operation(summary = "Criar um novo usuário (Etapa 1)")
    @ApiResponse(
            responseCode = "201",
            description = "Usuário criado com sucesso e tokens retornados")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "E-mail já existe")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    ResponseEntity<UserCreatedResponseDTO> register(
            UserRequestDTO data, HttpServletRequest request);

    @Operation(summary = "Atualizar perfil complementar do usuário (Etapa 2)")
    @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<UserContextDTO> updateProfile(
            AuthenticatedUser principal, UserProfileUpdateDTO data);

    @Operation(summary = "Atualizar endereço do usuário (Etapa 2)")
    @ApiResponse(responseCode = "200", description = "Endereço atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<UserContextDTO> updateAddress(
            AuthenticatedUser principal, UserAddressUpdateDTO data);

    @Operation(summary = "Obter informações do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Informações do usuário obtidas com sucesso")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<UserContextDTO> getUserProfile(AuthenticatedUser principal);

    @Operation(summary = "Alterar a senha do usuário autenticado")
    @ApiResponse(responseCode = "204", description = "Senha alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> changePassword(AuthenticatedUser principal, ChangePasswordData data);
}
