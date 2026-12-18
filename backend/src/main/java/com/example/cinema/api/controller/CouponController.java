package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.CouponControllerDoc;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.coupon.ListUserAvailableCouponsUseCase;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupons")
public class CouponController implements CouponControllerDoc {

    private final ListUserAvailableCouponsUseCase listUserAvailableCouponsUseCase;

    public CouponController(ListUserAvailableCouponsUseCase listUserAvailableCouponsUseCase) {
        this.listUserAvailableCouponsUseCase = listUserAvailableCouponsUseCase;
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<List<CouponResponseDTO>> getMyCoupons(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        List<CouponResponseDTO> coupons =
                listUserAvailableCouponsUseCase.execute(principal.getId());
        return ResponseEntity.ok(coupons);
    }
}
