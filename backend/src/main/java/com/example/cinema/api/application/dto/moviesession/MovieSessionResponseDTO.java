package com.example.cinema.api.application.dto.moviesession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovieSessionResponseDTO {
    private Long id;

    private LocalDate showDate;

    private LocalTime startTime;
    private LocalTime endTime;

    private BigDecimal basePrice;

    private boolean canceled;

    private Long roomId;
    private Long exhibitionId;
}
