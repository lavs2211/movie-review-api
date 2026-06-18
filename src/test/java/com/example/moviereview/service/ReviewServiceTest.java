package com.example.moviereview.service;

import com.example.moviereview.dto.ReviewCreateDto;
import com.example.moviereview.dto.ReviewDto;
import com.example.moviereview.entity.Movie;
import com.example.moviereview.entity.Review;
import com.example.moviereview.exception.ResourceNotFoundException;
import com.example.moviereview.repository.MovieRepository;
import com.example.moviereview.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private ReviewService reviewService;

    private Movie movie;
    private Review review;
    private ReviewCreateDto createDto;
    private UUID movieId;
    private UUID reviewId;

    @BeforeEach
    void setUp() {
        movieId = UUID.randomUUID();
        reviewId = UUID.randomUUID();

        movie = Movie.builder()
                .id(movieId)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .genre("Sci-Fi")
                .averageRating(0.0)
                .build();

        review = Review.builder()
                .id(reviewId)
                .movie(movie)
                .reviewerName("Alice")
                .rating(5)
                .commentary("Masterpiece!")
                .createdAt(LocalDateTime.now())
                .build();

        createDto = ReviewCreateDto.builder()
                .reviewerName("Alice")
                .rating(5)
                .commentary("Masterpiece!")
                .build();
    }

    @Test
    void addReview_ShouldSaveReviewAndTriggerAverageRatingUpdate() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        doNothing().when(movieService).updateMovieAverageRating(movieId);

        ReviewDto result = reviewService.addReview(movieId, createDto);

        assertNotNull(result);
        assertEquals(reviewId, result.getId());
        assertEquals("Alice", result.getReviewerName());
        verify(movieRepository, times(1)).findById(movieId);
        verify(reviewRepository, times(1)).save(any(Review.class));
        verify(movieService, times(1)).updateMovieAverageRating(movieId);
    }

    @Test
    void addReview_WhenMovieNotExists_ShouldThrowResourceNotFoundException() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reviewService.addReview(movieId, createDto));
        verify(movieRepository, times(1)).findById(movieId);
        verify(reviewRepository, never()).save(any(Review.class));
        verify(movieService, never()).updateMovieAverageRating(any(UUID.class));
    }

    @Test
    void getReviewById_WhenExists_ShouldReturnReviewDto() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        ReviewDto result = reviewService.getReviewById(reviewId);

        assertNotNull(result);
        assertEquals(reviewId, result.getId());
        verify(reviewRepository, times(1)).findById(reviewId);
    }

    @Test
    void getReviewById_WhenNotExists_ShouldThrowResourceNotFoundException() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reviewService.getReviewById(reviewId));
        verify(reviewRepository, times(1)).findById(reviewId);
    }

    @Test
    void updateReview_WhenExists_ShouldSaveAndTriggerAverageRatingUpdate() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        doNothing().when(movieService).updateMovieAverageRating(movieId);

        ReviewCreateDto updateDto = ReviewCreateDto.builder()
                .reviewerName("Alice Cooper")
                .rating(4)
                .commentary("A bit confusing but great.")
                .build();

        ReviewDto result = reviewService.updateReview(reviewId, updateDto);

        assertNotNull(result);
        verify(reviewRepository, times(1)).findById(reviewId);
        verify(reviewRepository, times(1)).save(any(Review.class));
        verify(movieService, times(1)).updateMovieAverageRating(movieId);
    }

    @Test
    void deleteReview_WhenExists_ShouldDeleteAndTriggerAverageRatingUpdate() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        doNothing().when(reviewRepository).delete(review);
        doNothing().when(movieService).updateMovieAverageRating(movieId);

        assertDoesNotThrow(() -> reviewService.deleteReview(reviewId));

        verify(reviewRepository, times(1)).findById(reviewId);
        verify(reviewRepository, times(1)).delete(review);
        verify(movieService, times(1)).updateMovieAverageRating(movieId);
    }

    @Test
    void getReviewsByMovieId_ShouldReturnPageOfReviewDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> page = new PageImpl<>(Collections.singletonList(review));
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(reviewRepository.findByMovieId(movieId, pageable)).thenReturn(page);

        Page<ReviewDto> result = reviewService.getReviewsByMovieId(movieId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Alice", result.getContent().get(0).getReviewerName());
        verify(movieRepository, times(1)).existsById(movieId);
        verify(reviewRepository, times(1)).findByMovieId(movieId, pageable);
    }
}
