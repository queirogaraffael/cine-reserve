package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.coupon.CouponCreateDTO;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Coupons Admin")
public interface CouponAdminControllerDoc {

    @Operation(summary = "Criar um novo cupom")
    @ApiResponse(responseCode = "201", description = "Cupom criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<CouponResponseDTO> createCoupon(
            CouponCreateDTO data, AuthenticatedUser adminUser);

    @Operation(summary = "Ativar ou desativar um cupom")
    @ApiResponse(responseCode = "204", description = "Status do cupom alterado com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @ApiResponse(responseCode = "404", description = "Cupom não encontrado")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> toggleCouponStatus(Long id, boolean active, AuthenticatedUser adminUser);
}
