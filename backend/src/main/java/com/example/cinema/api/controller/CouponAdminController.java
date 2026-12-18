package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.CouponAdminControllerDoc;
import com.example.cinema.api.dto.coupon.CouponCreateDTO;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.coupon.CreateCouponUseCase;
import com.example.cinema.api.usecase.coupon.ToggleCouponStatusUseCase;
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

@RestController
@RequestMapping("/api/admin/coupons")
public class CouponAdminController implements CouponAdminControllerDoc {

    private final CreateCouponUseCase createCouponUseCase;
    private final ToggleCouponStatusUseCase toggleCouponStatusUseCase;

    public CouponAdminController(
            CreateCouponUseCase createCouponUseCase,
            ToggleCouponStatusUseCase toggleCouponStatusUseCase) {
        this.createCouponUseCase = createCouponUseCase;
        this.toggleCouponStatusUseCase = toggleCouponStatusUseCase;
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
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

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> toggleCouponStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal AuthenticatedUser adminUser) {
        toggleCouponStatusUseCase.execute(id, active, adminUser);
        return ResponseEntity.noContent().build();
    }
}
