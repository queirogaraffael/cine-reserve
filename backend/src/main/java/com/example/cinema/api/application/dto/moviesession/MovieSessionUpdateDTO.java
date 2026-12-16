package com.example.cinema.api.application.dto.moviesession;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovieSessionUpdateDTO {

    @NotNull(message = "A data da sessÃ£o nÃ£o pode ser nula")
    @FutureOrPresent(message = "A data da sessÃ£o nÃ£o pode estar no passado")
    private LocalDate showDate;

    @NotNull(message = "A hora inicial da sessÃ£o nÃ£o pode ser nula")
    private LocalTime startTime;

    @NotNull(message = "A hora final da sessÃ£o nÃ£o pode ser nula")
    private LocalTime endTime;

    @NotNull(message = "O valor nÃ£o pode ser nulo")
    @Positive(message = "O valor deve ser maior que zero")
    private BigDecimal basePrice;

    private Long roomId;
    private Long exhibitionId;

    private Boolean canceled;
}
