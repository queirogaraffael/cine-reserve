package com.example.cinema.api.controller;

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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Auth")
@RestController
@RequestMapping("/api/auth")
public class LoginController {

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

    @Operation(
            summary = "Login do usuÃ¡rio",
            description =
                    """
                Autentica o usuÃ¡rio utilizando username e senha e retorna um Access Token (JWT)
                e um Refresh Token.

                Este endpoint tambÃ©m registra a sessÃ£o do dispositivo para controle de seguranÃ§a.

                InformaÃ§Ãµes coletadas:

                â€¢ X-Device-Id â†’ Identificador Ãºnico do dispositivo (obrigatÃ³rio)
                â€¢ User-Agent â†’ InformaÃ§Ãµes do navegador ou aplicativo cliente
                â€¢ EndereÃ§o IP â†’ Obtido automaticamente da requisiÃ§Ã£o

                Esses dados sÃ£o utilizados para:

                â€¢ Controle de sessÃµes por dispositivo
                â€¢ RevogaÃ§Ã£o individual de sessÃµes
                â€¢ Maior seguranÃ§a contra uso indevido de tokens
                """)
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Login realizado com sucesso. Tokens retornados.",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TokenRefreshResponseDTO.class))),
                @ApiResponse(
                        responseCode = "400",
                        description = "Dados da requisiÃ§Ã£o invÃ¡lidos",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Credenciais invÃ¡lidas",
                        content = @Content),
                @ApiResponse(
                        responseCode = "500",
                        description = "Erro interno do servidor",
                        content = @Content)
            })
    @Parameter(
            name = "X-Device-Id",
            description = "Identificador Ãºnico do dispositivo. Recomenda-se utilizar UUID.",
            required = true,
            in = ParameterIn.HEADER,
            example = "550e8400-e29b-41d4-a716-446655440000")
    @PostMapping("/login")
    public ResponseEntity<TokenRefreshResponseDTO> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                            description = "Credenciais do usuÃ¡rio",
                            required = true,
                            content =
                                    @Content(schema = @Schema(implementation = UserLoginDTO.class)))
                    @RequestBody
                    @Valid
                    UserLoginDTO data,
            HttpServletRequest request) {

        String deviceId = request.getHeader("X-Device-Id");
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();

        return ResponseEntity.ok(loginUseCase.execute(data, deviceId, userAgent, ip));
    }

    @Operation(
            summary = "Atualizar access token",
            description =
                    "Gera um novo token JWT de acesso utilizando um refresh token vÃ¡lido. "
                            + "O refresh token deve ser vÃ¡lido, nÃ£o expirado e nÃ£o revogado. "
                            + "Este endpoint permite que o usuÃ¡rio continue autenticado sem "
                            + "precisar realizar login novamente.")
    @ApiResponse(responseCode = "200", description = "Novo token de acesso gerado com sucesso.")
    @ApiResponse(responseCode = "400", description = "Refresh token nÃ£o informado ou invÃ¡lido.")
    @ApiResponse(
            responseCode = "401",
            description = "Refresh token invÃ¡lido, expirado ou revogado.")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor.")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(
            @RequestBody @Valid RefreshTokenDTO refreshToken) {
        return ResponseEntity.ok(refreshTokenUseCase.execute(refreshToken));
    }

    @Operation(
            summary = "Rotacionar refresh token",
            description =
                    """
            Invalida o refresh token atual e gera um novo refresh token junto com um novo access token.

            Este processo aumenta a seguranÃ§a e previne reutilizaÃ§Ã£o de refresh tokens roubados.

            Comportamento:

            â€¢ O refresh token antigo Ã© invalidado imediatamente
            â€¢ Um novo refresh token Ã© criado
            â€¢ Um novo access token Ã© emitido
            """)
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Tokens rotacionados com sucesso.",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TokenRefreshResponseDTO.class))),
                @ApiResponse(
                        responseCode = "400",
                        description = "Refresh token nÃ£o informado",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Refresh token invÃ¡lido, expirado ou reutilizado",
                        content = @Content),
                @ApiResponse(responseCode = "500", description = "Erro interno", content = @Content)
            })
    @PostMapping("/refresh/rotate")
    public ResponseEntity<TokenRefreshResponseDTO> rotateRefreshToken(
            @RequestBody @Valid RefreshTokenDTO refreshToken) {
        return ResponseEntity.ok(rotateRefreshTokenUseCase.execute(refreshToken.getToken()));
    }

    @Operation(
            summary = "Listar sessÃµes ativas",
            description =
                    """
            Retorna todas as sessÃµes ativas do usuÃ¡rio autenticado.

            Cada sessÃ£o representa um dispositivo onde o usuÃ¡rio realizou login.

            InformaÃ§Ãµes retornadas:

            â€¢ Device ID
            â€¢ User Agent
            â€¢ EndereÃ§o IP
            â€¢ Data de criaÃ§Ã£o

            Permite ao usuÃ¡rio visualizar e gerenciar seus dispositivos conectados.
            """)
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "SessÃµes retornadas com sucesso",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserSessionDTO.class))),
                @ApiResponse(
                        responseCode = "401",
                        description = "UsuÃ¡rio nÃ£o autenticado",
                        content = @Content),
                @ApiResponse(responseCode = "500", description = "Erro interno", content = @Content)
            })
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/sessions")
    public ResponseEntity<Set<UserSessionDTO>> getSessions(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(getActiveSessionsUseCase.execute(principal.getId()));
    }

    @Operation(
            summary = "Logout de todas as sessÃµes",
            description =
                    """
            Encerra todas as sessÃµes ativas do usuÃ¡rio autenticado.

            ApÃ³s esta operaÃ§Ã£o:

            â€¢ Todos os refresh tokens serÃ£o invalidados
            â€¢ Todos os dispositivos serÃ£o desconectados
            â€¢ SerÃ¡ necessÃ¡rio realizar login novamente

            Recomendado em caso de:

            â€¢ Dispositivo roubado
            â€¢ Suspeita de comprometimento
            """)
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "204",
                        description = "Todas as sessÃµes encerradas com sucesso"),
                @ApiResponse(
                        responseCode = "401",
                        description = "UsuÃ¡rio nÃ£o autenticado",
                        content = @Content),
                @ApiResponse(responseCode = "500", description = "Erro interno", content = @Content)
            })
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/logout/all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal AuthenticatedUser principal) {
        logoutAllSessionsUseCase.execute(principal.getId());

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Logout do usuÃ¡rio",
            description =
                    "Realiza o logout do usuÃ¡rio invalidando o refresh token informado. "
                            + "ApÃ³s o logout, o refresh token nÃ£o poderÃ¡ mais ser utilizado para "
                            + "gerar novos tokens de acesso. "
                            + "Isso encerra efetivamente a sessÃ£o do usuÃ¡rio.")
    @ApiResponse(
            responseCode = "204",
            description = "Logout realizado com sucesso. Refresh token invalidado.")
    @ApiResponse(responseCode = "400", description = "Refresh token nÃ£o informado ou invÃ¡lido.")
    @ApiResponse(
            responseCode = "401",
            description = "Refresh token invÃ¡lido, expirado ou jÃ¡ invalidado.")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor.")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid RefreshTokenDTO refreshToken) {
        logoutUseCase.execute(refreshToken);
        return ResponseEntity.noContent().build();
    }
}
