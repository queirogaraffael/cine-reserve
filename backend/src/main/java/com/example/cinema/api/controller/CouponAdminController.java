package com.example.cinema.api.controller;

import com.example.cinema.api.dto.coupon.CouponCreateDTO;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.coupon.CreateCouponUseCase;
import com.example.cinema.api.usecase.coupon.ToggleCouponStatusUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Coupons Admin")
@RestController
@RequestMapping("/api/admin/coupons")
public class CouponAdminController {

    private final CreateCouponUseCase createCouponUseCase;
    private final ToggleCouponStatusUseCase toggleCouponStatusUseCase;

    public CouponAdminController(
            CreateCouponUseCase createCouponUseCase,
            ToggleCouponStatusUseCase toggleCouponStatusUseCase) {
        this.createCouponUseCase = createCouponUseCase;
        this.toggleCouponStatusUseCase = toggleCouponStatusUseCase;
    }

    @Operation(summary = "Criar um novo cupom")
    @ApiResponse(responseCode = "201", description = "Cupom criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<CouponResponseDTO> createCoupon(
            @RequestBody @Valid CouponCreateDTO data,
            @AuthenticationPrincipal AuthenticatedUser adminUser) {
        CouponResponseDTO created = createCouponUseCase.execute(data, adminUser);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{code}")
                        .buildAndExpand(created.getCode())
                        .toUri();

        return ResponseEntity.created(uri).body(created);
    }

    @Operation(summary = "Ativar ou desativar um cupom")
    @ApiResponse(responseCode = "204", description = "Status do cupom alterado com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso negado")
    @ApiResponse(responseCode = "404", description = "Cupom não encontrado")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> toggleCouponStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal AuthenticatedUser adminUser) {
        toggleCouponStatusUseCase.execute(id, active, adminUser);
        return ResponseEntity.noContent().build();
    }
}
