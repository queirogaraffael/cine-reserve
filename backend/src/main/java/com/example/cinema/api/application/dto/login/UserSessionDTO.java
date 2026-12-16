package com.example.cinema.api.application.dto.login;

import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSessionDTO {

    private UUID userId;

    private String deviceId;

    private String userAgent;

    private String ip;

    private Instant createdAt;
}
