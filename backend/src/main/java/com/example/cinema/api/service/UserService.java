package com.example.cinema.api.service;

import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.domain.user.exception.UserNotFoundException;
import com.example.cinema.api.dto.user.UserContactDTO;
import com.example.cinema.api.repository.UserRepository;
import java.util.UUID;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findById(UUID id) {
        return findByIdOrThrow(id, "Usuário não encontrado: " + id);
    }

    @Transactional(readOnly = true)
    public User findByIdOrThrow(UUID id, String notFoundMessage) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> new UserNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public UserContactDTO findContactByIdOrThrow(UUID id, String notFoundMessage) {
        return userRepository
                .findProjectedById(id)
                .map(p -> new UserContactDTO(p.getName(), p.getEmail()))
                .orElseThrow(() -> new UserNotFoundException(notFoundMessage));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        return userRepository
                .findByEmail(normalizedEmail)
                .orElseThrow(
                        () -> new UsernameNotFoundException("Usuário não encontrado: " + email));
    }
}
