package com.example.cinema.api.service;

import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.domain.coupon.CouponStatus;
import com.example.cinema.api.repository.CouponRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional(readOnly = true)
    public List<Coupon> findAvailableByUserId(UUID userId) {
        return couponRepository.findByUserIdAndStatusAndActiveTrue(userId, CouponStatus.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return couponRepository.existsByCode(code);
    }

    @Transactional(readOnly = true)
    public Coupon findByIdOrThrow(Long id) {
        return couponRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cupom não encontrado"));
    }

    @Transactional
    public Coupon save(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    public String generateUniqueCode() {
        String generated;
        do {
            generated = "CINE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (couponRepository.existsByCode(generated));
        return generated;
    }
}
