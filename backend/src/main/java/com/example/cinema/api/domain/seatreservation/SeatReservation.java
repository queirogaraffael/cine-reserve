package com.example.cinema.api.domain.seatreservation;

import com.example.cinema.api.domain.movie.MovieSession;
import com.example.cinema.api.domain.movie.exception.MovieSessionRequiredException;
import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.room.Seat;
import com.example.cinema.api.domain.seatreservation.exception.ReservationCannotBeCancelledException;
import com.example.cinema.api.domain.seatreservation.exception.ReservationCannotBeConsumedException;
import com.example.cinema.api.domain.seatreservation.exception.ReservationExpiredException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "seat_reservations")
@Entity
public class SeatReservation {

    private static final int EXPIRATION_MINUTES = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    @ToString.Exclude
    @Setter
    private MovieSession movieSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    @ToString.Exclude
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    private Order order;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    private LocalDateTime expiresAt;

    public SeatReservation(MovieSession movieSession, Seat seat, Order order) {

        if (movieSession == null) {
            throw new MovieSessionRequiredException("SessÃ£o Ã© obrigatÃ³ria.");
        }

        if (seat == null) {
            throw new IllegalArgumentException("Assento Ã© obrigatÃ³rio.");
        }

        if (order == null) {
            throw new IllegalArgumentException("Pedido Ã© obrigatÃ³rio.");
        }

        this.seat = seat;
        this.order = order;

        this.status = ReservationStatus.RESERVED;
        this.expiresAt = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);

        movieSession.addSeatReservation(this);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public void consume() {
        if (status != ReservationStatus.RESERVED) {
            throw new ReservationCannotBeConsumedException("Reserva invÃ¡lida para consumo");
        }

        if (isExpired()) {
            throw new ReservationExpiredException("Reserva expirada");
        }

        this.status = ReservationStatus.CONSUMED;
    }

    public void cancel() {

        if (status != ReservationStatus.RESERVED) {
            throw new ReservationCannotBeCancelledException("Reserva nÃ£o pode ser cancelada");
        }

        this.status = ReservationStatus.CANCELLED;
    }

    public void expire() {
        this.status = ReservationStatus.EXPIRED;
    }
}
