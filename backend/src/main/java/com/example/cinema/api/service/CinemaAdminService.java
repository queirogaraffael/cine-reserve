package com.example.cinema.api.service;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.UserRole;
import com.example.cinema.api.domain.user.exception.UserNotFoundException;
import com.example.cinema.api.repository.UserRepository;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CinemaAdminService {

    private final UserRepository userRepository;
    private final CinemaOwnershipValidator cinemaOwnershipValidator;

    public CinemaAdminService(
            UserRepository userRepository, CinemaOwnershipValidator cinemaOwnershipValidator) {
        this.userRepository = userRepository;
        this.cinemaOwnershipValidator = cinemaOwnershipValidator;
    }

    @Transactional(readOnly = true)
    public boolean existsUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> findAdminsByCinemaId(Long cinemaId, Pageable pageable) {
        return userRepository.findByCinemaIdAndRole(cinemaId, UserRole.CINEMA_ADMIN, pageable);
    }

    @Transactional(readOnly = true)
    public User findUserByIdOrThrow(UUID userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserById(UUID userId) {
        return userRepository.findById(userId);
    }

    public void validateCinemaOwnership(AuthenticatedUser user, Long targetCinemaId) {
        cinemaOwnershipValidator.validate(user, targetCinemaId);
    }
}
