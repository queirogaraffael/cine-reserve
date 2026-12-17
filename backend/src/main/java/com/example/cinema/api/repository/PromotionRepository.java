package com.example.cinema.api.repository;

import com.example.cinema.api.domain.promotion.Promotion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByCinemaIdAndActiveTrue(Long cinemaId);
}
