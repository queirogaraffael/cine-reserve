package com.example.cinema.api.controller;

import com.example.cinema.api.dto.genre.GenreRequestDTO;
import com.example.cinema.api.dto.genre.GenreResponseDTO;
import com.example.cinema.api.dto.genre.GenreUpdateDTO;
import com.example.cinema.api.usecase.genre.CreateGenreUseCase;
import com.example.cinema.api.usecase.genre.DeleteGenreUseCase;
import com.example.cinema.api.usecase.genre.GetGenreByIdUseCase;
import com.example.cinema.api.usecase.genre.ListGenresUseCase;
import com.example.cinema.api.usecase.genre.SearchGenresByNameUseCase;
import com.example.cinema.api.usecase.genre.UpdateGenreUseCase;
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

@Tag(name = "Genres")
@RestController
@RequestMapping("/api/genres")
public class GenreController {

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

    @Operation(summary = "Criar novo gênero", description = "Cria um novo gênero")
    @ApiResponse(responseCode = "201", description = "Gênero criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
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

    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}")
    @Operation(summary = "Buscar gênero por ID", description = "Retorna um gênero específico")
    @ApiResponse(responseCode = "200", description = "Gênero encontrado")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    public ResponseEntity<GenreResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok().body(getGenreByIdUseCase.execute(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar todos os gêneros paginados",
            description = "Retorna uma lista paginada de gêneros")
    @ApiResponse(responseCode = "200", description = "Lista de gêneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping()
    public ResponseEntity<Page<GenreResponseDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(listGenresUseCase.execute(page, size));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar gêneros por nome paginados",
            description = "Retorna uma lista paginada de gêneros filtrados pelo nome")
    @ApiResponse(responseCode = "200", description = "Lista de gêneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/search")
    public ResponseEntity<Page<GenreResponseDTO>> findByNameContainingIgnoreCase(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(searchGenresByNameUseCase.execute(name, page, size));
    }

    @Operation(summary = "Atualizar gênero", description = "Atualiza um gênero existente")
    @ApiResponse(responseCode = "200", description = "Gênero atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "409", description = "Gênero já existe com esse nome")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> update(
            @PathVariable Long id, @RequestBody @Valid GenreUpdateDTO dto) {
        return ResponseEntity.ok(updateGenreUseCase.execute(id, dto));
    }

    @Operation(
            summary = "Deletar gênero",
            description = "Inativa (soft delete) um gênero existente")
    @ApiResponse(responseCode = "204", description = "Gênero inativado com sucesso")
    @ApiResponse(responseCode = "404", description = "Gênero não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteGenreUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
