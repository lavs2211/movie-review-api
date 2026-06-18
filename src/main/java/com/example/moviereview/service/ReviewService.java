package com.example.moviereview.service;

import com.example.moviereview.dto.ReviewCreateDto;
import com.example.moviereview.dto.ReviewDto;
import com.example.moviereview.entity.Movie;
import com.example.moviereview.entity.Review;
import com.example.moviereview.exception.ResourceNotFoundException;
import com.example.moviereview.repository.MovieRepository;
import com.example.moviereview.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final MovieService movieService;

    @Transactional
    public ReviewDto addReview(UUID movieId, ReviewCreateDto createDto) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));

        Review review = Review.builder()
                .movie(movie)
                .reviewerName(createDto.getReviewerName())
                .rating(createDto.getRating())
                .commentary(createDto.getCommentary())
                .build();

        Review savedReview = reviewRepository.save(review);
        
        // Recalculate average rating
        movieService.updateMovieAverageRating(movieId);

        return mapToDto(savedReview);
    }

    @Transactional(readOnly = true)
    public ReviewDto getReviewById(UUID id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        return mapToDto(review);
    }

    @Transactional
    public ReviewDto updateReview(UUID id, ReviewCreateDto updateDto) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        review.setReviewerName(updateDto.getReviewerName());
        review.setRating(updateDto.getRating());
        review.setCommentary(updateDto.getCommentary());

        Review updatedReview = reviewRepository.save(review);

        // Recalculate average rating for the associated movie
        movieService.updateMovieAverageRating(review.getMovie().getId());

        return mapToDto(updatedReview);
    }

    @Transactional
    public void deleteReview(UUID id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        UUID movieId = review.getMovie().getId();
        reviewRepository.delete(review);

        // Recalculate average rating for the associated movie
        movieService.updateMovieAverageRating(movieId);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsByMovieId(UUID movieId, Pageable pageable) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }
        return reviewRepository.findByMovieId(movieId, pageable).map(this::mapToDto);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .movieId(review.getMovie().getId())
                .reviewerName(review.getReviewerName())
                .rating(review.getRating())
                .commentary(review.getCommentary())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
