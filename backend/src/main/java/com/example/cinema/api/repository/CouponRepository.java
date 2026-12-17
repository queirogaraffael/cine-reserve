package com.example.cinema.api.repository;

import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.domain.coupon.CouponStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    List<Coupon> findByUserIdAndStatusAndActiveTrue(UUID userId, CouponStatus status);

    Optional<Coupon> findByCode(String code);

    boolean existsByCode(String code);
}
