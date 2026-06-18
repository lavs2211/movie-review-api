package com.example.moviereview.service;

import com.example.moviereview.dto.MovieCreateDto;
import com.example.moviereview.dto.MovieDto;
import com.example.moviereview.entity.Movie;
import com.example.moviereview.exception.ResourceNotFoundException;
import com.example.moviereview.repository.MovieRepository;
import com.example.moviereview.repository.ReviewRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ReviewRepository reviewRepository;

    @Transactional
    public MovieDto createMovie(MovieCreateDto createDto) {
        Movie movie = Movie.builder()
                .title(createDto.getTitle())
                .director(createDto.getDirector())
                .releaseYear(createDto.getReleaseYear())
                .genre(createDto.getGenre())
                .averageRating(0.0)
                .build();

        Movie savedMovie = movieRepository.save(movie);
        return mapToDto(savedMovie);
    }

    @Transactional(readOnly = true)
    public MovieDto getMovieById(UUID id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return mapToDto(movie);
    }

    @Transactional
    public MovieDto updateMovie(UUID id, MovieCreateDto updateDto) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));

        movie.setTitle(updateDto.getTitle());
        movie.setDirector(updateDto.getDirector());
        movie.setReleaseYear(updateDto.getReleaseYear());
        movie.setGenre(updateDto.getGenre());

        Movie updatedMovie = movieRepository.save(movie);
        return mapToDto(updatedMovie);
    }

    @Transactional
    public void deleteMovie(UUID id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<MovieDto> getAllMovies(String title, String genre, Pageable pageable) {
        Specification<Movie> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (title != null && !title.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }
            if (genre != null && !genre.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("genre")), "%" + genre.toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return movieRepository.findAll(spec, pageable).map(this::mapToDto);
    }

    @Transactional
    public void updateMovieAverageRating(UUID movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));

        Double avgRating = reviewRepository.getAverageRatingForMovie(movieId);
        // Round to 2 decimal places for better display consistency
        if (avgRating != null) {
            movie.setAverageRating(Math.round(avgRating * 100.0) / 100.0);
        } else {
            movie.setAverageRating(0.0);
        }
        movieRepository.save(movie);
    }

    private MovieDto mapToDto(Movie movie) {
        return MovieDto.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .genre(movie.getGenre())
                .averageRating(movie.getAverageRating())
                .build();
    }
}
