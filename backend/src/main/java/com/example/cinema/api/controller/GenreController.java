package com.example.cinema.api.controller;

import com.example.cinema.api.application.dto.genre.GenreRequestDTO;
import com.example.cinema.api.application.dto.genre.GenreResponseDTO;
import com.example.cinema.api.application.dto.genre.GenreUpdateDTO;
import com.example.cinema.api.application.service.GenreService;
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

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @Operation(summary = "Criar novo gÃªnero", description = "Cria um novo gÃªnero")
    @ApiResponse(responseCode = "201", description = "GÃªnero criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validaÃ§Ã£o")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping()
    public ResponseEntity<GenreResponseDTO> createGenre(@RequestBody @Valid GenreRequestDTO dto) {

        GenreResponseDTO responseDTO = genreService.create(dto);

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
    @Operation(summary = "Buscar gÃªnero por ID", description = "Retorna um gÃªnero especÃ­fico")
    @ApiResponse(responseCode = "200", description = "GÃªnero encontrado")
    @ApiResponse(responseCode = "404", description = "GÃªnero nÃ£o encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    public ResponseEntity<GenreResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok().body(genreService.findById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar todos os gÃªneros paginados",
            description = "Retorna uma lista paginada de gÃªneros")
    @ApiResponse(responseCode = "200", description = "Lista de gÃªneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping()
    public ResponseEntity<Page<GenreResponseDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().body(genreService.findAllPageable(page, size));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Buscar gÃªneros por nome paginados",
            description = "Retorna uma lista paginada de gÃªneros filtrados pelo nome")
    @ApiResponse(responseCode = "200", description = "Lista de gÃªneros encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/search")
    public ResponseEntity<Page<GenreResponseDTO>> findByNameContainingIgnoreCase(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok()
                .body(genreService.findByNameContainingIgnoreCase(name, page, size));
    }

    @Operation(summary = "Atualizar gÃªnero", description = "Atualiza um gÃªnero existente")
    @ApiResponse(responseCode = "200", description = "GÃªnero atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "GÃªnero nÃ£o encontrado")
    @ApiResponse(responseCode = "400", description = "Erro de validaÃ§Ã£o")
    @ApiResponse(responseCode = "409", description = "GÃªnero jÃ¡ existe com esse nome")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> update(
            @PathVariable Long id, @RequestBody @Valid GenreUpdateDTO dto) {
        return ResponseEntity.ok(genreService.update(id, dto));
    }

    @Operation(
            summary = "Deletar gÃªnero",
            description = "Inativa (soft delete) um gÃªnero existente")
    @ApiResponse(responseCode = "204", description = "GÃªnero inativado com sucesso")
    @ApiResponse(responseCode = "404", description = "GÃªnero nÃ£o encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        genreService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
