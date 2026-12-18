package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.movie.MovieRequestDTO;
import com.example.cinema.api.dto.movie.MovieResponseDTO;
import com.example.cinema.api.dto.movie.MovieUpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

@Tag(name = "Movies")
public interface MovieControllerDoc {

    @Operation(summary = "Criar novo filme", description = "Cria um novo filme")
    @ApiResponse(responseCode = "201", description = "Filme criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieResponseDTO> createMovie(MovieRequestDTO dto);

    @Operation(summary = "Buscar filme por ID", description = "Busca um filme pelo ID")
    @ApiResponse(responseCode = "200", description = "Filme encontrado")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieResponseDTO> findById(Long id);

    @Operation(
            summary = "Buscar todos os filmes paginados",
            description = "Busca todos os filmes com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<MovieResponseDTO>> findAllPageable(int page, int size);

    @Operation(
            summary = "Buscar filmes disponíveis",
            description = "Busca filmes disponíveis (em cartaz) com paginação")
    @ApiResponse(responseCode = "200", description = "Lista de filmes disponível encontrada")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<MovieResponseDTO>> getAvailableMovies(int page, int size);

    @Operation(
            summary = "Busca paginada de filmes por título",
            description = "Busca filmes pelo título")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<MovieResponseDTO>> findByTitleContainingIgnoreCase(
            String title, int page, int size);

    @Operation(
            summary = "Busca paginada de filmes por gênero",
            description = "Busca filmes pelo gênero")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<MovieResponseDTO>> findByGenreId(Long genreId, int page, int size);

    @Operation(
            summary = "Busca paginada de filmes por título e gênero",
            description = "Busca filmes pelo título e gênero")
    @ApiResponse(responseCode = "200", description = "Lista de filmes encontrada")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Page<MovieResponseDTO>> findByTitleAndGenreId(
            String title, Long genreId, int page, int size);

    @Operation(summary = "Atualizar filme", description = "Atualiza um filme existente")
    @ApiResponse(responseCode = "200", description = "Filme atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "400", description = "Erro de validação")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<MovieResponseDTO> updateMovie(Long id, MovieUpdateDTO dto);

    @Operation(summary = "Deletar filme", description = "Inativa (soft delete) um filme existente")
    @ApiResponse(responseCode = "204", description = "Filme inativado com sucesso")
    @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<Void> deleteMovie(Long id);
}
