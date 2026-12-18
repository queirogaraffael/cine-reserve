package com.example.cinema.api.usecase.user;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.user.UserContextDTO;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetUserProfileUseCase {

    private final UserService userService;

    public GetUserProfileUseCase(UserService userService) {
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public UserContextDTO execute(UUID userId) {
        User user = userService.findById(userId);
        return new UserContextDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getGender(),
                user.isEmailConfirmed(),
                user.isActive(),
                user.getAddress(),
                user.getRole());
    }
}
