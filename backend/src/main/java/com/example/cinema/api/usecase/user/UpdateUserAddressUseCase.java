package com.example.cinema.api.usecase.user;

import com.example.cinema.api.domain.user.Address;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.user.UserAddressUpdateDTO;
import com.example.cinema.api.dto.user.UserContextDTO;
import com.example.cinema.api.service.UserService;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UpdateUserAddressUseCase {

    private final UserService userService;

    public UpdateUserAddressUseCase(UserService userService) {
        this.userService = userService;
    }

    @Transactional
    public UserContextDTO execute(UUID userId, UserAddressUpdateDTO data) {
        User user = userService.findById(userId);
        Address address =
                new Address(
                        data.getZipCode(),
                        data.getStreet(),
                        data.getNumber(),
                        data.getComplement(),
                        data.getNeighborhood(),
                        data.getCity(),
                        data.getState());
        user.updateAddress(address);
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
