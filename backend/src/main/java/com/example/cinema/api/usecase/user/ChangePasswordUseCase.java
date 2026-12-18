package com.example.cinema.api.usecase.user;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.exception.InvalidPasswordException;
import com.example.cinema.api.dto.user.ChangePasswordData;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ChangePasswordUseCase {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public ChangePasswordUseCase(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void execute(UUID userId, ChangePasswordData data) {
        User user = userService.findById(userId);

        if (!passwordEncoder.matches(data.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Senha atual incorreta");
        }

        user.changePassword(passwordEncoder.encode(data.getNewPassword()));
        userService.save(user);
    }
}
