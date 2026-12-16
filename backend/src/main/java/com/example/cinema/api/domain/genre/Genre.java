package com.example.cinema.api.domain.genre;

import com.example.cinema.api.domain.genre.exception.GenreNameRequiredException;
import com.example.cinema.api.domain.movie.Movie;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private boolean active = true;

    @OneToMany(mappedBy = "genre", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @Setter(AccessLevel.NONE)
    private List<Movie> movies = new ArrayList<>();

    public Genre(String name) {

        if (name == null || name.isBlank()) {
            throw new GenreNameRequiredException("O nome do gÃªnero Ã© obrigatÃ³rio.");
        }

        this.name = name;
    }

    public void addMovie(Movie movie) {
        movies.add(movie);
        movie.setGenre(this);
    }
}
