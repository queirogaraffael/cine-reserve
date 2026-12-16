package com.example.cinema.api.application.dto.user;

import com.example.cinema.api.domain.user.UserRole;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreatedResponseDTO {
    private UUID id;
    private String name;
    private String email;
    private UserRole role;
    private String accessToken;
    private String refreshToken;
}
