package com.example.cinema.api.controller;

import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.coupon.ListUserAvailableCouponsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Coupons")
@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final ListUserAvailableCouponsUseCase listUserAvailableCouponsUseCase;

    public CouponController(ListUserAvailableCouponsUseCase listUserAvailableCouponsUseCase) {
        this.listUserAvailableCouponsUseCase = listUserAvailableCouponsUseCase;
    }

    @Operation(summary = "Obter cupons disponíveis do usuário")
    @ApiResponse(responseCode = "200", description = "Cupons obtidos com sucesso")
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/me")
    public ResponseEntity<List<CouponResponseDTO>> getMyCoupons(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        List<CouponResponseDTO> coupons =
                listUserAvailableCouponsUseCase.execute(principal.getId());
        return ResponseEntity.ok(coupons);
    }
}
