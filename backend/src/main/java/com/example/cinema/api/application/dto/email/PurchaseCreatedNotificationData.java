package com.example.cinema.api.application.dto.email;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PurchaseCreatedNotificationData {

    private final String name;
    private final String email;
    private final LocalDateTime purchaseDate;
    private final BigDecimal totalPrice;
}
