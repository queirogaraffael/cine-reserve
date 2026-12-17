package com.example.cinema.api.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.repository.CinemaRepository;
import com.example.cinema.api.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CinemaAdminServiceTest {

    @Mock private UserRepository userRepositoryJpa;

    @Mock private CinemaRepository cinemaRepositoryJpa;

    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private CinemaAdminService cinemaAdminService;

    @Test
    void createCinemaAdmin_success() {
        Cinema cinema = new Cinema();
        ReflectionTestUtils.setField(cinema, "id", 1L);

        UserRequestDTO request =
                new UserRequestDTO("Admin", "admin@teste.com", "12345678", "11999999999");

        when(cinemaRepositoryJpa.findById(1L)).thenReturn(Optional.of(cinema));
        when(userRepositoryJpa.existsByEmail("admin@teste.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("encoded");

        cinemaAdminService.createCinemaAdmin(1L, request);

        verify(userRepositoryJpa, times(1)).save(any(User.class));
    }
}
