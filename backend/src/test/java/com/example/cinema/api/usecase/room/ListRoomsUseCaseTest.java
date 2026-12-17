package com.example.cinema.api.usecase.room;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.dto.room.RoomResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.RoomService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ListRoomsUseCaseTest {

    @Mock private RoomService roomService;

    @InjectMocks private ListRoomsUseCase listRoomsUseCase;

    @Test
    void getAllRooms_superAdmin_returnsAllRooms() {
        AuthenticatedUser superAdmin =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")),
                        null);

        Page<RoomResponseDTO> expectedPage =
                new PageImpl<>(
                        List.of(
                                new RoomResponseDTO(1L, "Sala A", 1L),
                                new RoomResponseDTO(2L, "Sala B", 2L)));

        when(roomService.findAllPaginado(any(Pageable.class))).thenReturn(expectedPage);

        Page<RoomResponseDTO> result = listRoomsUseCase.execute(0, 10, superAdmin);

        assertEquals(2, result.getTotalElements());
        verify(roomService).findAllPaginado(any(Pageable.class));
    }

    @Test
    void getAllRooms_cinemaAdmin_returnsOnlyOwnCinemaRooms() {
        Long cinemaId = 3L;
        AuthenticatedUser cinemaAdmin =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        cinemaId);

        Page<RoomResponseDTO> expectedPage =
                new PageImpl<>(List.of(new RoomResponseDTO(10L, "Sala X", cinemaId)));

        when(roomService.findAllByCinemaIdPaginado(eq(cinemaId), any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<RoomResponseDTO> result = listRoomsUseCase.execute(0, 10, cinemaAdmin);

        assertEquals(1, result.getTotalElements());
        assertEquals(cinemaId, result.getContent().get(0).getCinemaId());
        verify(roomService).findAllByCinemaIdPaginado(eq(cinemaId), any(Pageable.class));
    }
}
