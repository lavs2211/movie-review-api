package com.example.moviereview.controller;

import com.example.moviereview.dto.ReviewCreateDto;
import com.example.moviereview.dto.ReviewDto;
import com.example.moviereview.service.ReviewService;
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
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Review Controller", description = "Endpoints for managing Movie Reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/movies/{movieId}/reviews")
    @Operation(summary = "Add a review to a movie", description = "Creates a new review associated with the specified movie ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review created successfully",
                    content = @Content(schema = @Schema(implementation = ReviewDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<ReviewDto> addReview(
            @PathVariable UUID movieId,
            @Valid @RequestBody ReviewCreateDto createDto) {
        ReviewDto createdReview = reviewService.addReview(movieId, createDto);
        return new ResponseEntity<>(createdReview, HttpStatus.CREATED);
    }

    @GetMapping("/movies/{movieId}/reviews")
    @Operation(summary = "Get reviews for a movie", description = "Retrieves a paginated and sorted list of reviews associated with a movie ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved reviews"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Page<ReviewDto>> getReviewsByMovieId(
            @PathVariable UUID movieId,
            @ParameterObject @PageableDefault(sort = "createdAt") Pageable pageable) {
        Page<ReviewDto> reviews = reviewService.getReviewsByMovieId(movieId, pageable);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/reviews/{id}")
    @Operation(summary = "Get review by ID", description = "Retrieves a single review's details by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ReviewDto.class))),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    public ResponseEntity<ReviewDto> getReviewById(@PathVariable UUID id) {
        ReviewDto reviewDto = reviewService.getReviewById(id);
        return ResponseEntity.ok(reviewDto);
    }

    @PutMapping("/reviews/{id}")
    @Operation(summary = "Update an existing review", description = "Updates a review's reviewer, rating, or commentary by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review updated successfully",
                    content = @Content(schema = @Schema(implementation = ReviewDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    public ResponseEntity<ReviewDto> updateReview(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewCreateDto updateDto) {
        ReviewDto updatedReview = reviewService.updateReview(id, updateDto);
        return ResponseEntity.ok(updatedReview);
    }

    @DeleteMapping("/reviews/{id}")
    @Operation(summary = "Delete a review", description = "Removes a review by its ID and updates the associated movie's average rating")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Review deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
