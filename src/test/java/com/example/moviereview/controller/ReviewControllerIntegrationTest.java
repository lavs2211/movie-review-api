package com.example.moviereview.controller;

import com.example.moviereview.dto.ReviewCreateDto;
import com.example.moviereview.entity.Movie;
import com.example.moviereview.entity.Review;
import com.example.moviereview.repository.MovieRepository;
import com.example.moviereview.repository.ReviewRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReviewControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie savedMovie;

    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        movieRepository.deleteAll();

        Movie movie = Movie.builder()
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .genre("Sci-Fi")
                .averageRating(0.0)
                .build();
        savedMovie = movieRepository.save(movie);
    }

    @Test
    void addReview_ShouldAddAndRecalculateAverageRating() throws Exception {
        ReviewCreateDto review1Dto = ReviewCreateDto.builder()
                .reviewerName("Bob")
                .rating(5)
                .commentary("Amazing!")
                .build();

        mockMvc.perform(post("/api/movies/{movieId}/reviews", savedMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(review1Dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.reviewerName", is("Bob")))
                .andExpect(jsonPath("$.rating", is(5)))
                .andExpect(jsonPath("$.movieId", is(savedMovie.getId().toString())));

        // Add a second review
        ReviewCreateDto review2Dto = ReviewCreateDto.builder()
                .reviewerName("Alice")
                .rating(3)
                .commentary("Decent movie.")
                .build();

        mockMvc.perform(post("/api/movies/{movieId}/reviews", savedMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(review2Dto)))
                .andExpect(status().isCreated());

        // Check if average rating is recalculated ( (5 + 3) / 2 = 4.0 )
        Movie updatedMovie = movieRepository.findById(savedMovie.getId()).orElseThrow();
        assertEquals(4.0, updatedMovie.getAverageRating());
    }

    @Test
    void addReview_WithInvalidPayload_ShouldReturn400() throws Exception {
        ReviewCreateDto invalidDto = ReviewCreateDto.builder()
                .reviewerName("") // Blank reviewer name is invalid
                .rating(10) // Rating > 5 is invalid
                .commentary("Bad rating!")
                .build();

        mockMvc.perform(post("/api/movies/{movieId}/reviews", savedMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.validationErrors.reviewerName", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.rating", notNullValue()));
    }

    @Test
    void getReviewsByMovieId_ShouldReturnPaginatedReviews() throws Exception {
        Review review = Review.builder()
                .movie(savedMovie)
                .reviewerName("Bob")
                .rating(5)
                .commentary("Amazing!")
                .build();
        reviewRepository.save(review);

        mockMvc.perform(get("/api/movies/{movieId}/reviews", savedMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].reviewerName", is("Bob")));
    }

    @Test
    void updateReview_ShouldUpdateAndRecalculateAverageRating() throws Exception {
        Review review = Review.builder()
                .movie(savedMovie)
                .reviewerName("Bob")
                .rating(5)
                .commentary("Amazing!")
                .build();
        Review savedReview = reviewRepository.save(review);
        movieRepository.save(savedMovie); // Save updated relation with reviews list
        movieRepository.findById(savedMovie.getId()).ifPresent(m -> m.setAverageRating(5.0));

        ReviewCreateDto updateDto = ReviewCreateDto.builder()
                .reviewerName("Bob Updated")
                .rating(2) // Change rating to 2
                .commentary("Changed my mind.")
                .build();

        mockMvc.perform(put("/api/reviews/{id}", savedReview.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewerName", is("Bob Updated")))
                .andExpect(jsonPath("$.rating", is(2)));

        Movie updatedMovie = movieRepository.findById(savedMovie.getId()).orElseThrow();
        assertEquals(2.0, updatedMovie.getAverageRating());
    }

    @Test
    void deleteReview_ShouldDeleteAndRecalculateAverageRating() throws Exception {
        Review review1 = Review.builder()
                .movie(savedMovie)
                .reviewerName("Bob")
                .rating(5)
                .commentary("Amazing!")
                .build();
        Review review2 = Review.builder()
                .movie(savedMovie)
                .reviewerName("Alice")
                .rating(1)
                .commentary("Terrible!")
                .build();
        Review savedReview1 = reviewRepository.save(review1);
        Review savedReview2 = reviewRepository.save(review2);

        // Seed initial average: (5 + 1) / 2 = 3.0
        savedMovie.setAverageRating(3.0);
        movieRepository.save(savedMovie);

        // Delete Bob's review (leaves Alice's rating: 1.0)
        mockMvc.perform(delete("/api/reviews/{id}", savedReview1.getId()))
                .andExpect(status().isNoContent());

        Movie updatedMovie = movieRepository.findById(savedMovie.getId()).orElseThrow();
        assertEquals(1.0, updatedMovie.getAverageRating());
    }
}
