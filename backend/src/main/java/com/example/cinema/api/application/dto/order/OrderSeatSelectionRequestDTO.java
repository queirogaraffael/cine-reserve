package com.example.cinema.api.application.dto.order;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class OrderSeatSelectionRequestDTO {

    @NotEmpty private Set<Long> seatIds;
}
