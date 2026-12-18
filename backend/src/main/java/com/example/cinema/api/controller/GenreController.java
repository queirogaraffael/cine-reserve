package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.GenreControllerDoc;
import com.example.cinema.api.dto.genre.GenreRequestDTO;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.dto.genre.GenreUpdateDTO;
import com.example.cinema.api.usecase.genre.CreateGenreUseCase;
import com.example.cinema.api.usecase.genre.DeleteGenreUseCase;
import com.example.cinema.api.usecase.genre.GetGenreByIdUseCase;
import com.example.cinema.api.usecase.genre.ListGenresUseCase;
import com.example.cinema.api.usecase.genre.SearchGenresByNameUseCase;
import com.example.cinema.api.usecase.genre.UpdateGenreUseCase;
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
@RequestMapping("/api/genres")
public class GenreController implements GenreControllerDoc {

    private final CreateGenreUseCase createGenreUseCase;
    private final GetGenreByIdUseCase getGenreByIdUseCase;
    private final ListGenresUseCase listGenresUseCase;
    private final SearchGenresByNameUseCase searchGenresByNameUseCase;
    private final UpdateGenreUseCase updateGenreUseCase;
    private final DeleteGenreUseCase deleteGenreUseCase;

    public GenreController(
            CreateGenreUseCase createGenreUseCase,
            GetGenreByIdUseCase getGenreByIdUseCase,
            ListGenresUseCase listGenresUseCase,
            SearchGenresByNameUseCase searchGenresByNameUseCase,
            UpdateGenreUseCase updateGenreUseCase,
            DeleteGenreUseCase deleteGenreUseCase) {
        this.createGenreUseCase = createGenreUseCase;
        this.getGenreByIdUseCase = getGenreByIdUseCase;
        this.listGenresUseCase = listGenresUseCase;
        this.searchGenresByNameUseCase = searchGenresByNameUseCase;
        this.updateGenreUseCase = updateGenreUseCase;
        this.deleteGenreUseCase = deleteGenreUseCase;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping()
    public ResponseEntity<GenreResponseDTO> createGenre(@RequestBody @Valid GenreRequestDTO dto) {
        GenreResponseDTO responseDTO = createGenreUseCase.execute(dto);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(responseDTO.getId())
                        .toUri();
        return ResponseEntity.created(uri).body(responseDTO);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok().body(getGenreByIdUseCase.execute(id));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<Page<GenreResponseDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listGenresUseCase.execute(page, size));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<GenreResponseDTO>> findByNameContainingIgnoreCase(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(searchGenresByNameUseCase.execute(name, page, size));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> update(
            @PathVariable Long id, @RequestBody @Valid GenreUpdateDTO dto) {
        return ResponseEntity.ok(updateGenreUseCase.execute(id, dto));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteGenreUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
