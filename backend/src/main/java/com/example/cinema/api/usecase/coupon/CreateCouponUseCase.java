package com.example.cinema.api.usecase.coupon;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.domain.coupon.CouponStatus;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.coupon.CouponCreateDTO;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.CinemaAdminService;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.CouponService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateCouponUseCase {

    private final CouponService couponService;
    private final CinemaService cinemaService;
    private final CinemaAdminService cinemaAdminService;

    public CreateCouponUseCase(
            CouponService couponService,
            CinemaService cinemaService,
            CinemaAdminService cinemaAdminService) {
        this.couponService = couponService;
        this.cinemaService = cinemaService;
        this.cinemaAdminService = cinemaAdminService;
    }

    @Transactional
    public CouponResponseDTO execute(CouponCreateDTO data, AuthenticatedUser adminUser) {
        String code =
                (data.getCode() != null && !data.getCode().isBlank())
                        ? data.getCode()
                        : couponService.generateUniqueCode();

        if (couponService.existsByCode(code)) {
            throw new IllegalArgumentException("O código do cupom já existe");
        }

        Long finalCinemaId = data.getCinemaId();

        boolean isCinemaAdmin =
                adminUser.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_CINEMA_ADMIN"));

        if (isCinemaAdmin) {
            finalCinemaId = adminUser.getCinemaId();
            if (finalCinemaId == null) {
                throw new IllegalStateException("O CINEMA_ADMIN não possui um cinema vinculado.");
            }
        }

        Cinema cinema = null;
        if (finalCinemaId != null) {
            cinema =
                    cinemaService
                            .findById(finalCinemaId)
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "ID do cinema não encontrado"));
        }

        User targetUser = null;
        if (data.getUserId() != null) {
            targetUser =
                    cinemaAdminService
                            .findUserById(data.getUserId())
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "ID do usuário não encontrado"));
        }

        Coupon coupon =
                Coupon.builder()
                        .code(code)
                        .description(data.getDescription())
                        .discountType(data.getDiscountType())
                        .discountValue(data.getDiscountValue())
                        .expirationDate(data.getExpirationDate())
                        .user(targetUser)
                        .cinema(cinema)
                        .status(CouponStatus.AVAILABLE)
                        .build();

        Coupon saved = couponService.save(coupon);
        return mapToDTO(saved);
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
