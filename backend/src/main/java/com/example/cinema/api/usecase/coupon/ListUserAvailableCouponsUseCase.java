package com.example.cinema.api.usecase.coupon;

import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.service.CouponService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListUserAvailableCouponsUseCase {

    private final CouponService couponService;

    public ListUserAvailableCouponsUseCase(CouponService couponService) {
        this.couponService = couponService;
    }

    @Transactional(readOnly = true)
    public List<CouponResponseDTO> execute(UUID userId) {
        return couponService.findAvailableByUserId(userId).stream().map(this::mapToDTO).toList();
    }

    private CouponResponseDTO mapToDTO(Coupon coupon) {
        return CouponResponseDTO.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .expirationDate(coupon.getExpirationDate())
                .userId(coupon.getUser() != null ? coupon.getUser().getId() : null)
                .cinemaId(coupon.getCinema() != null ? coupon.getCinema().getId() : null)
                .status(coupon.getStatus())
                .active(coupon.isActive())
                .build();
    }
}
