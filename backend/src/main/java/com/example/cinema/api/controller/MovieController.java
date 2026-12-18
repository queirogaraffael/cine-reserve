package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.MovieControllerDoc;
import com.example.cinema.api.dto.movie.MovieRequestDTO;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.dto.movie.MovieUpdateDTO;
import com.example.cinema.api.usecase.movie.CreateMovieUseCase;
import com.example.cinema.api.usecase.movie.DeleteMovieUseCase;
import com.example.cinema.api.usecase.movie.GetMovieByIdUseCase;
import com.example.cinema.api.usecase.movie.ListAvailableMoviesUseCase;
import com.example.cinema.api.usecase.movie.ListMoviesByGenreUseCase;
import com.example.cinema.api.usecase.movie.ListMoviesUseCase;
import com.example.cinema.api.usecase.movie.SearchMoviesByTitleAndGenreUseCase;
import com.example.cinema.api.usecase.movie.SearchMoviesByTitleUseCase;
import com.example.cinema.api.usecase.movie.UpdateMovieUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/movies")
public class MovieController implements MovieControllerDoc {

    private final CreateMovieUseCase createMovieUseCase;
    private final GetMovieByIdUseCase getMovieByIdUseCase;
    private final ListMoviesUseCase listMoviesUseCase;
    private final ListAvailableMoviesUseCase listAvailableMoviesUseCase;
    private final SearchMoviesByTitleUseCase searchMoviesByTitleUseCase;
    private final ListMoviesByGenreUseCase listMoviesByGenreUseCase;
    private final SearchMoviesByTitleAndGenreUseCase searchMoviesByTitleAndGenreUseCase;
    private final UpdateMovieUseCase updateMovieUseCase;
    private final DeleteMovieUseCase deleteMovieUseCase;

    public MovieController(
            CreateMovieUseCase createMovieUseCase,
            GetMovieByIdUseCase getMovieByIdUseCase,
            ListMoviesUseCase listMoviesUseCase,
            ListAvailableMoviesUseCase listAvailableMoviesUseCase,
            SearchMoviesByTitleUseCase searchMoviesByTitleUseCase,
            ListMoviesByGenreUseCase listMoviesByGenreUseCase,
            SearchMoviesByTitleAndGenreUseCase searchMoviesByTitleAndGenreUseCase,
            UpdateMovieUseCase updateMovieUseCase,
            DeleteMovieUseCase deleteMovieUseCase) {
        this.createMovieUseCase = createMovieUseCase;
        this.getMovieByIdUseCase = getMovieByIdUseCase;
        this.listMoviesUseCase = listMoviesUseCase;
        this.listAvailableMoviesUseCase = listAvailableMoviesUseCase;
        this.searchMoviesByTitleUseCase = searchMoviesByTitleUseCase;
        this.listMoviesByGenreUseCase = listMoviesByGenreUseCase;
        this.searchMoviesByTitleAndGenreUseCase = searchMoviesByTitleAndGenreUseCase;
        this.updateMovieUseCase = updateMovieUseCase;
        this.deleteMovieUseCase = deleteMovieUseCase;
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping()
    public ResponseEntity<MovieResponseDTO> createMovie(@RequestBody @Valid MovieRequestDTO dto) {
        MovieResponseDTO movieResponseDTO = createMovieUseCase.execute(dto);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(movieResponseDTO.getId())
                        .toUri();

        return ResponseEntity.created(uri).body(movieResponseDTO);
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok().body(getMovieByIdUseCase.execute(id));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping()
    public ResponseEntity<Page<MovieResponseDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listMoviesUseCase.execute(page, size));
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @GetMapping("/available")
    public ResponseEntity<Page<MovieResponseDTO>> getAvailableMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(listAvailableMoviesUseCase.execute(page, size));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<MovieResponseDTO>> findByTitleContainingIgnoreCase(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(searchMoviesByTitleUseCase.execute(title, page, size));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/genre/{genreId}")
    public ResponseEntity<Page<MovieResponseDTO>> findByGenreId(
            @PathVariable Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listMoviesByGenreUseCase.execute(genreId, page, size));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/search/genre/{genreId}")
    public ResponseEntity<Page<MovieResponseDTO>> findByTitleAndGenreId(
            @RequestParam String title,
            @PathVariable Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok()
                .body(searchMoviesByTitleAndGenreUseCase.execute(title, genreId, page, size));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> updateMovie(
            @PathVariable Long id, @RequestBody @Valid MovieUpdateDTO dto) {
        return ResponseEntity.ok(updateMovieUseCase.execute(id, dto));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        deleteMovieUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
