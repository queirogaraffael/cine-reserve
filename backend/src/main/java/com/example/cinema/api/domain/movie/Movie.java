package com.example.cinema.api.domain.movie;

import com.example.cinema.api.domain.genre.Genre;
import com.example.cinema.api.domain.movie.exception.InvalidMovieDurationException;
import com.example.cinema.api.domain.movie.exception.MovieDescriptionRequiredException;
import com.example.cinema.api.domain.movie.exception.MovieGenreRequiredException;
import com.example.cinema.api.domain.movie.exception.MovieRatingRequiredException;
import com.example.cinema.api.domain.movie.exception.MovieTitleRequiredException;
import com.example.cinema.api.domain.movie.exception.ReleaseDateRequiredException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Setter private String title;
    @Setter private String description;
    @Setter private LocalDate releaseDate;
    @Setter private int duration;
    @Setter private String imageUrl;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovieRating rating;

    @Column(nullable = false)
    private boolean inTheaters = true;

    @Column(nullable = false)
    private boolean preRelease = false;

    private boolean active = true;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id", nullable = false)
    @ToString.Exclude
    private Genre genre;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    @ToString.Exclude
    @Setter(AccessLevel.NONE)
    private List<MovieExhibition> exhibitions = new ArrayList<>();

    public Movie(
            String title,
            String description,
            LocalDate releaseDate,
            int duration,
            String imageUrl,
            Genre genre,
            MovieRating rating,
            boolean preRelease) {
        if (title == null || title.isBlank()) {
            throw new MovieTitleRequiredException("O tÃ­tulo do filme Ã© obrigatÃ³rio.");
        }
        if (description == null || description.isBlank()) {
            throw new MovieDescriptionRequiredException("A descriÃ§Ã£o do filme Ã© obrigatÃ³ria.");
        }
        if (releaseDate == null) {
            throw new ReleaseDateRequiredException("A data de lanÃ§amento Ã© obrigatÃ³ria.");
        }
        if (duration <= 0) {
            throw new InvalidMovieDurationException(
                    "A duraÃ§Ã£o do filme deve ser maior que zero.");
        }
        if (genre == null) {
            throw new MovieGenreRequiredException("O gÃªnero do filme Ã© obrigatÃ³rio.");
        }
        if (rating == null) {
            throw new MovieRatingRequiredException("A classificaÃ§Ã£o indicativa Ã© obrigatÃ³ria.");
        }
        this.title = title;
        this.description = description;
        this.releaseDate = releaseDate;
        this.duration = duration;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.inTheaters = true;
        this.preRelease = preRelease;
        genre.addMovie(this);
    }

    public void addExhibition(MovieExhibition exhibition) {
        if (!exhibitions.contains(exhibition)) {
            exhibitions.add(exhibition);
        }
    }

    public void putInTheaters() {
        this.inTheaters = true;
    }

    public void takeOffTheaters() {
        this.inTheaters = false;
    }

    public void setPreReleaseStatus(boolean status) {
        this.preRelease = status;
    }
}
