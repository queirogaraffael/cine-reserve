package com.example.cinema.api.usecase.coupon;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.coupon.Coupon;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.service.CouponService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ToggleCouponStatusUseCaseTest {

    @Mock private CouponService couponService;

    @InjectMocks private ToggleCouponStatusUseCase toggleCouponStatusUseCase;

    @Test
    void shouldToggleCouponStatusAsSuperAdmin() {
        AuthenticatedUser superAdmin =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")),
                        null);

        Coupon coupon = new Coupon();
        coupon.setId(10L);
        coupon.activate();

        when(couponService.findByIdOrThrow(10L)).thenReturn(coupon);

        toggleCouponStatusUseCase.execute(10L, false, superAdmin);

        assertFalse(coupon.isActive());
        verify(couponService).save(coupon);
    }

    @Test
    void shouldFailToggleCouponStatusForCinemaAdminOtherCinema() {
        AuthenticatedUser cinemaAdmin =
                new AuthenticatedUser(
                        UUID.randomUUID(),
                        List.of(new SimpleGrantedAuthority("ROLE_CINEMA_ADMIN")),
                        99L);

        Cinema cinema = new Cinema();
        ReflectionTestUtils.setField(cinema, "id", 1L);

        Coupon coupon = new Coupon();
        coupon.setId(10L);
        coupon.setCinema(cinema);

        when(couponService.findByIdOrThrow(10L)).thenReturn(coupon);

        assertThrows(
                SecurityException.class,
                () -> toggleCouponStatusUseCase.execute(10L, false, cinemaAdmin));
    }
}
