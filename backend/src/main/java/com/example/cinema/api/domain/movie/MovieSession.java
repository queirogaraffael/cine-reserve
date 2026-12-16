package com.example.cinema.api.domain.movie;

import com.example.cinema.api.domain.movie.exception.InvalidMovieSessionTimeRangeException;
import com.example.cinema.api.domain.movie.exception.MovieExhibitionRequiredException;
import com.example.cinema.api.domain.movie.exception.MovieSessionNoLongerAvailableException;
import com.example.cinema.api.domain.movie.exception.MovieSessionNotAvailableForPurchaseException;
import com.example.cinema.api.domain.movie.exception.RoomCinemaMismatchException;
import com.example.cinema.api.domain.room.Room;
import com.example.cinema.api.domain.room.exception.RoomRequiredException;
import com.example.cinema.api.domain.seatreservation.SeatReservation;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class MovieSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private LocalDate showDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal basePrice;
    private boolean canceled;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    @ToString.Exclude
    private Room cinemaRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exhibition_id", nullable = false)
    @ToString.Exclude
    private MovieExhibition movieExhibition;

    @OneToMany(mappedBy = "movieSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Setter(AccessLevel.NONE)
    @ToString.Exclude
    private List<SeatReservation> seatReservations = new ArrayList<>();

    public MovieSession(
            LocalDate showDate,
            LocalTime startTime,
            LocalTime endTime,
            BigDecimal basePrice,
            Room cinemaRoom,
            MovieExhibition movieExhibition) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new InvalidMovieSessionTimeRangeException(
                    "A hora de inÃ­cio deve ser antes da hora de tÃ©rmino.");
        }
        if (cinemaRoom == null) {
            throw new RoomRequiredException("Room nÃ£o pode ser nulo");
        }
        if (movieExhibition == null) {
            throw new MovieExhibitionRequiredException("ExibiÃ§Ã£o nÃ£o pode ser nula");
        }
        if (!cinemaRoom.getCinema().getId().equals(movieExhibition.getCinema().getId())) {
            throw new RoomCinemaMismatchException(
                    "A sala pertence a um cinema diferente da exibiÃ§Ã£o.");
        }
        this.showDate = showDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.basePrice = basePrice;
        this.canceled = false;
        this.cinemaRoom = cinemaRoom;
        this.movieExhibition = movieExhibition;

        cinemaRoom.addSession(this);
        movieExhibition.addSession(this);
    }

    public void addSeatReservation(SeatReservation reservation) {
        if (!seatReservations.contains(reservation)) {
            seatReservations.add(reservation);
            reservation.setMovieSession(this);
        }
    }

    @Transient
    public MovieSessionStatus getStatus() {
        if (canceled) {
            return MovieSessionStatus.CANCELED;
        }
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        if (today.isBefore(showDate) || (today.isEqual(showDate) && now.isBefore(startTime))) {
            return MovieSessionStatus.SCHEDULED;
        }
        if (today.isEqual(showDate)
                && (now.equals(startTime) || now.isAfter(startTime))
                && now.isBefore(endTime)) {
            return MovieSessionStatus.ACTIVE;
        }
        return MovieSessionStatus.FINISHED;
    }

    @Transient
    public void validateAvailabilityForReservation() {
        if (canceled) {
            throw new MovieSessionNotAvailableForPurchaseException(
                    "Esta sessÃ£o foi cancelada e nÃ£o aceita mais reservas.");
        }
        LocalDateTime cutoff = LocalDateTime.of(showDate, startTime).minusHours(1);
        if (!LocalDateTime.now().isBefore(cutoff)) {
            throw new MovieSessionNotAvailableForPurchaseException(
                    "As reservas online se encerram 1 hora antes do inÃ­cio do filme.");
        }
    }

    @Transient
    public void validateAvailabilityForPayment() {
        if (canceled) {
            throw new MovieSessionNoLongerAvailableException(
                    "Esta sessÃ£o foi cancelada e o pagamento nÃ£o pode ser processado.");
        }
        LocalDateTime sessionStart = LocalDateTime.of(showDate, startTime);
        if (!LocalDateTime.now().isBefore(sessionStart)) {
            throw new MovieSessionNoLongerAvailableException(
                    "O tempo limite para pagamento expirou, pois a sessÃ£o jÃ¡ comeÃ§ou ou estÃ¡ prestes a comeÃ§ar.");
        }
    }
}
