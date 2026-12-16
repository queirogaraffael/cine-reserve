package com.example.cinema.api.application.dto.email;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentCardInitiatedNotificationData {

    private String name;
    private String email;
    private LocalDateTime paymentDate;
    private BigDecimal totalPrice;
}
