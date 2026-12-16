package com.example.cinema.api.domain.registration.event;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmailVerificationEvent {
    private UUID userId;
    private String email;
    private String name;
    private String code;
}
