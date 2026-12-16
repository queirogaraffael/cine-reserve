package com.example.cinema.api.domain.movie;

import com.example.cinema.api.domain.cinema.Cinema;
import com.example.cinema.api.domain.movie.exception.MovieExhibitionDataRequiredException;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"movie_id", "cinema_id", "format", "audio"})
        })
@Entity
public class MovieExhibition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    @ToString.Exclude
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_id", nullable = false)
    @ToString.Exclude
    private Cinema cinema;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovieFormat format;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AudioType audio;

    @Column(nullable = false)
    private boolean active = true;

    @Setter
    @Column(nullable = false, length = 255)
    private String title;

    @OneToMany(mappedBy = "movieExhibition", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<MovieSession> sessions = new ArrayList<>();

    public MovieExhibition(Movie movie, Cinema cinema, MovieFormat format, AudioType audio) {
        if (movie == null || cinema == null || format == null || audio == null) {
            throw new MovieExhibitionDataRequiredException(
                    "Filme, cinema, formato e Ã¡udio sÃ£o obrigatÃ³rios para criar uma exibiÃ§Ã£o.");
        }
        this.movie = movie;
        this.cinema = cinema;
        this.format = format;
        this.audio = audio;
        this.active = true;
        this.title = movie.getTitle() + " " + format.getLabel() + " " + audio.getLabel();
        movie.addExhibition(this);
        cinema.addExhibition(this);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addSession(MovieSession session) {
        if (!sessions.contains(session)) {
            sessions.add(session);
        }
    }
}
