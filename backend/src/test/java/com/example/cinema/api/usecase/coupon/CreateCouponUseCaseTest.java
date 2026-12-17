package com.example.cinema.api.usecase.coupon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.domain.coupon.DiscountType;
import com.example.cinema.api.dto.coupon.CouponCreateDTO;
import com.example.cinema.api.dto.coupon.CouponResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.CinemaAdminService;
import com.example.cinema.api.service.CinemaService;
import com.example.cinema.api.service.CouponService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CreateCouponUseCaseTest {

    @Mock private CouponService couponService;
    @Mock private CinemaService cinemaService;
    @Mock private CinemaAdminService cinemaAdminService;

    @InjectMocks private CreateCouponUseCase createCouponUseCase;

    private UUID userId;
    private Long cinemaId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        cinemaId = 1L;
    }

    @Test
    void shouldCreateCouponAsSuperAdmin_Global() {
        AuthenticatedUser superAdmin =
                new AuthenticatedUser(
                        userId, List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")), null);

        CouponCreateDTO dto =
                new CouponCreateDTO(
                        "GLOBAL10",
                        "10% de desconto global",
                        DiscountType.PERCENTAGE,
                        new BigDecimal("10.0"),
                        null,
                        null,
                        null);

        when(couponService.existsByCode("GLOBAL10")).thenReturn(false);
        when(couponService.save(any(Coupon.class)))
                .thenAnswer(
                        i -> {
                            Coupon c = i.getArgument(0);
                            c.setId(10L);
                            return c;
                        });

        CouponResponseDTO response = createCouponUseCase.execute(dto, superAdmin);

        assertNotNull(response);
        assertEquals("GLOBAL10", response.getCode());
        assertNull(response.getCinemaId());

        ArgumentCaptor<Coupon> couponCaptor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponService).save(couponCaptor.capture());
        assertNull(couponCaptor.getValue().getCinema());
    }

    @Test
    void shouldForceCinemaIdForCinemaAdmin() {
        AuthenticatedUser cinemaAdmin =
                new AuthenticatedUser(
                        userId, List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")), cinemaId);

        CouponCreateDTO dto =
                new CouponCreateDTO(
                        null,
                        "Desconto fixo",
                        DiscountType.FIXED_VALUE,
                        new BigDecimal("5.0"),
                        null,
                        null,
                        null);

        when(couponService.generateUniqueCode()).thenReturn("CINE-12345678");
        when(couponService.existsByCode(anyString())).thenReturn(false);
        when(cinemaService.findById(cinemaId)).thenReturn(Optional.of(new Cinema()));
        when(couponService.save(any(Coupon.class)))
                .thenAnswer(
                        i -> {
                            Coupon c = i.getArgument(0);
                            c.setId(20L);
                            return c;
                        });

        CouponResponseDTO response = createCouponUseCase.execute(dto, cinemaAdmin);

        assertNotNull(response.getCode());
        assertTrue(response.getCode().startsWith("CINE-"));

        ArgumentCaptor<Coupon> couponCaptor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponService).save(couponCaptor.capture());
        assertNotNull(couponCaptor.getValue().getCinema());
    }

    @Test
    void shouldThrowExceptionIfCinemaIdNotFound() {
        AuthenticatedUser cinemaAdmin =
                new AuthenticatedUser(
                        userId, List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")), cinemaId);

        CouponCreateDTO dto =
                new CouponCreateDTO(
                        null,
                        "Desconto fixo",
                        DiscountType.FIXED_VALUE,
                        new BigDecimal("5.0"),
                        null,
                        null,
                        null);

        when(couponService.generateUniqueCode()).thenReturn("CINE-12345678");
        when(couponService.existsByCode(anyString())).thenReturn(false);
        when(cinemaService.findById(cinemaId)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> createCouponUseCase.execute(dto, cinemaAdmin));
    }
}
