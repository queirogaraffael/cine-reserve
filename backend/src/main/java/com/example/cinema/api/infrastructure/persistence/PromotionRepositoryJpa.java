package com.example.cinema.api.infrastructure.persistence;

import com.example.cinema.api.domain.promotion.Promotion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionRepositoryJpa extends JpaRepository<Promotion, Long> {
    List<Promotion> findByCinemaIdAndActiveTrue(Long cinemaId);
}
