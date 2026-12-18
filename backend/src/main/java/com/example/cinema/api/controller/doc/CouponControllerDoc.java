package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

@Tag(name = "Coupons")
public interface CouponControllerDoc {

    @Operation(summary = "Obter cupons disponíveis do usuário")
    @ApiResponse(responseCode = "200", description = "Cupons obtidos com sucesso")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<List<CouponResponseDTO>> getMyCoupons(AuthenticatedUser principal);
}
