package com.example.moviereview.controller;

import com.example.moviereview.dto.MovieCreateDto;
import com.example.moviereview.dto.MovieDto;
import com.example.moviereview.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movie Controller", description = "Endpoints for managing Movies")
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    @Operation(summary = "Create a new movie", description = "Adds a movie to the catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Movie created successfully",
                    content = @Content(schema = @Schema(implementation = MovieDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload")
    })
    public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody MovieCreateDto createDto) {
        MovieDto createdMovie = movieService.createMovie(createDto);
        return new ResponseEntity<>(createdMovie, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Retrieves movie details by its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movie retrieved successfully",
                    content = @Content(schema = @Schema(implementation = MovieDto.class))),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieDto> getMovieById(@PathVariable UUID id) {
        MovieDto movieDto = movieService.getMovieById(id);
        return ResponseEntity.ok(movieDto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing movie", description = "Updates an existing movie by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movie updated successfully",
                    content = @Content(schema = @Schema(implementation = MovieDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieDto> updateMovie(@PathVariable UUID id, @Valid @RequestBody MovieCreateDto updateDto) {
        MovieDto updatedMovie = movieService.updateMovie(id, updateDto);
        return ResponseEntity.ok(updatedMovie);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a movie", description = "Removes a movie and all its reviews from the catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Movie deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteMovie(@PathVariable UUID id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List all movies", description = "Retrieves a paginated and sorted list of movies, with optional filtering by title and genre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of movies")
    })
    public ResponseEntity<Page<MovieDto>> getAllMovies(
            @Parameter(description = "Filter by title (case-insensitive, partial match)")
            @RequestParam(required = false) String title,
            @Parameter(description = "Filter by genre (case-insensitive, partial match)")
            @RequestParam(required = false) String genre,
            @ParameterObject @PageableDefault(sort = "title") Pageable pageable) {
        Page<MovieDto> movies = movieService.getAllMovies(title, genre, pageable);
        return ResponseEntity.ok(movies);
    }
}
