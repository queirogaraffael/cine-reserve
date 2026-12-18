package com.example.cinema.api.usecase.user;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.user.UserContextDTO;
import com.example.cinema.api.dto.user.UserProfileUpdateDTO;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateUserProfileUseCase {

    private final UserService userService;

    public UpdateUserProfileUseCase(UserService userService) {
        this.userService = userService;
    }

    @Transactional
    public UserContextDTO execute(UUID userId, UserProfileUpdateDTO data) {
        User user = userService.findById(userId);
        user.completeProfile(data.getGender(), data.getBirthdate(), data.getCpf());
        User saved = userService.save(user);
        return new UserContextDTO(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone(),
                saved.getGender(),
                saved.isEmailConfirmed(),
                saved.isActive(),
                saved.getAddress(),
                saved.getRole());
    }
}
