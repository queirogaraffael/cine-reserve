package com.example.cinema.api.usecase.room;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;

import com.example.cinema.api.dto.room.RoomRequestDTO;
import com.example.cinema.api.mapper.RoomMapper;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.security.CinemaOwnershipValidator;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.RoomService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CreateRoomUseCaseTest {

    @Mock private RoomService roomService;
    @Mock private CinemaService cinemaService;
    @Mock private CinemaOwnershipValidator cinemaOwnershipValidator;
    @Mock private RoomMapper roomMapper;

    @InjectMocks private CreateRoomUseCase createRoomUseCase;

    @Test
    void createRoom_asCinemaAdmin_wrongCinema_throwsAccessDenied() {
        AuthenticatedUser user =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        2L);
        RoomRequestDTO request = new RoomRequestDTO();
        request.setName("Sala 1");
        request.setCinemaId(1L);

        doThrow(
                        new AccessDeniedException(
                                "Você não tem permissão para acessar ou modificar este cinema."))
                .when(cinemaOwnershipValidator)
                .validate(user, 1L);

        assertThrows(AccessDeniedException.class, () -> createRoomUseCase.execute(request, user));
    }
}
