package com.example.cinema.api.domain.user.event;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserCreatedEvent {
    private UUID userId;
    private String name;
    private String email;
    private String codigoVerificacao;
}
