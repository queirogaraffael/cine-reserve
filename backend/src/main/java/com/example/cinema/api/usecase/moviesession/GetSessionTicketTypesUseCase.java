package com.example.cinema.api.usecase.moviesession;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.promotion.Promotion;
import com.example.cinema.api.domain.ticket.TicketType;
import com.example.cinema.api.dto.ticket.TicketTypeDTO;
import com.example.cinema.api.service.MovieSessionService;
import com.example.cinema.api.service.PromotionService;
import com.example.cinema.api.service.TicketTypeService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetSessionTicketTypesUseCase {

    private final MovieSessionService movieSessionService;
    private final TicketTypeService ticketTypeService;
    private final PromotionService promotionService;

    public GetSessionTicketTypesUseCase(
            MovieSessionService movieSessionService,
            TicketTypeService ticketTypeService,
            PromotionService promotionService) {
        this.movieSessionService = movieSessionService;
        this.ticketTypeService = ticketTypeService;
        this.promotionService = promotionService;
    }

    @Transactional(readOnly = true)
    public List<TicketTypeDTO> execute(Long sessionId) {
        MovieSession session =
                movieSessionService.findByIdOrThrow(sessionId, "Sessão não encontrada.");

        List<TicketType> tickets = ticketTypeService.findAll();
        List<Promotion> activePromotions =
                promotionService.findActiveByCinemaId(session.getCinemaRoom().getCinema().getId());
        Promotion appliedPromotion =
                activePromotions.stream()
                        .filter(p -> p.appliesTo(session))
                        .findFirst()
                        .orElse(null);

        return tickets.stream()
                .map(
                        ticket -> {
                            BigDecimal finalPrice = ticket.getPrice();
                            if (appliedPromotion != null) {
                                if (appliedPromotion.getFixedPrice() != null) {
                                    finalPrice = appliedPromotion.getFixedPrice();
                                } else if (appliedPromotion.getDiscountPercentage() != null) {
                                    finalPrice =
                                            finalPrice.multiply(
                                                    BigDecimal.ONE.subtract(
                                                            appliedPromotion
                                                                    .getDiscountPercentage()
                                                                    .divide(
                                                                            BigDecimal.valueOf(
                                                                                    100))));
                                }
                            }
                            return new TicketTypeDTO(
                                    ticket.getId(),
                                    ticket.getName(),
                                    ticket.getDescription(),
                                    ticket.getCategory().name(),
                                    finalPrice,
                                    ticket.getPrice());
                        })
                .toList();
    }
}
