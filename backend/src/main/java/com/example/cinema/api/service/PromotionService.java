package com.example.cinema.api.service;

import com.example.cinema.api.domain.promotion.Promotion;
import com.example.cinema.api.repository.PromotionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Transactional(readOnly = true)
    public List<Promotion> findActiveByCinemaId(Long cinemaId) {
        return promotionRepository.findByCinemaIdAndActiveTrue(cinemaId);
    }
}
