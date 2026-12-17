package com.example.cinema.api.usecase.cinema;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.user.User;
import com.example.cinema.api.dto.user.UserRequestDTO;
import com.example.cinema.api.service.CinemaAdminService;
import com.example.cinema.api.service.CinemaService;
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
class CreateCinemaAdminUseCaseTest {

    @Mock private CinemaService cinemaService;
    @Mock private CinemaAdminService cinemaAdminService;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private CreateCinemaAdminUseCase createCinemaAdminUseCase;

    @Test
    void createCinemaAdmin_success() {
        Cinema cinema = new Cinema();
        ReflectionTestUtils.setField(cinema, "id", 1L);

        UserRequestDTO request =
                new UserRequestDTO("Admin", "admin@teste.com", "12345678", "11999999999");

        when(cinemaService.findByIdOrThrow(1L)).thenReturn(cinema);
        when(cinemaAdminService.existsUserByEmail("admin@teste.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("encoded");

        createCinemaAdminUseCase.execute(1L, request);

        verify(cinemaAdminService, times(1)).saveUser(any(User.class));
    }
}
