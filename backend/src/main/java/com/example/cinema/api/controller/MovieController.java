package com.example.cinema.api.controller;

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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Movies")
@RequestMapping("/api/movies")
public class MovieController {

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

    @Operation(summary = "Criar novo filme", description = "Cria um novo filme")
    @ApiResponse(responseCode = "201", description = "Filme criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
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

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Buscar filme por ID", description = "Busca um filme pelo ID")
    @ApiResponse(responseCode = "200", description = "Filme encontrado")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok().body(getMovieByIdUseCase.execute(id));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar todos os filmes paginados",
            description = "Busca todos os filmes com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping()
    public ResponseEntity<Page<MovieResponseDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listMoviesUseCase.execute(page, size));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CINEMA_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar filmes disponíveis",
            description = "Busca filmes disponíveis (em cartaz) com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de filmes disponível encontrada")
    @GetMapping("/available")
    public ResponseEntity<Page<MovieResponseDTO>> getAvailableMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(listAvailableMoviesUseCase.execute(page, size));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Busca paginada de filmes por título",
            description = "Busca filmes pelo título")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/search")
    public ResponseEntity<Page<MovieResponseDTO>> findByTitleContainingIgnoreCase(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(searchMoviesByTitleUseCase.execute(title, page, size));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Busca paginada de filmes por gênero",
            description = "Busca filmes pelo gênero")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/genre/{genreId}")
    public ResponseEntity<Page<MovieResponseDTO>> findByGenreId(
            @PathVariable Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listMoviesByGenreUseCase.execute(genreId, page, size));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Busca paginada de filmes por título e gênero",
            description = "Busca filmes pelo título e gênero")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/search/genre/{genreId}")
    public ResponseEntity<Page<MovieResponseDTO>> findByTitleAndGenreId(
            @RequestParam String title,
            @PathVariable Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok()
                .body(searchMoviesByTitleAndGenreUseCase.execute(title, genreId, page, size));
    }

    @Operation(summary = "Atualizar filme", description = "Atualiza um filme existente")
    @ApiResponse(responseCode = "200", description = "Filme atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> updateMovie(
            @PathVariable Long id, @RequestBody @Valid MovieUpdateDTO dto) {
        return ResponseEntity.ok(updateMovieUseCase.execute(id, dto));
    }

    @Operation(summary = "Deletar filme", description = "Inativa (soft delete) um filme existente")
    @ApiResponse(responseCode = "204", description = "Filme inativado com sucesso")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        deleteMovieUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
