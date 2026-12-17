package com.example.cinema.api.usecase.coupon;

import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.CouponService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ToggleCouponStatusUseCase {

    private final CouponService couponService;

    public ToggleCouponStatusUseCase(CouponService couponService) {
        this.couponService = couponService;
    }

    @Transactional
    public void execute(Long id, boolean active, AuthenticatedUser adminUser) {
        Coupon coupon = couponService.findByIdOrThrow(id);

        boolean isCinemaAdmin =
                adminUser.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_CINEMA_ADMIN"));

        if (isCinemaAdmin) {
            Long adminCinemaId = adminUser.getCinemaId();
            if (coupon.getCinema() == null || !coupon.getCinema().getId().equals(adminCinemaId)) {
                throw new SecurityException("Sem permissão para alterar este cupom");
            }
        }

        if (active) {
            coupon.activate();
        } else {
            coupon.deactivate();
        }

        couponService.save(coupon);
    }
}
