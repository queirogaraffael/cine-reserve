package com.example.cinema.api.application.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateOrderRequestDTO {

    @NotNull private Long sessionId;

    @NotEmpty @Valid private List<OrderItemRequestDTO> items;
}
