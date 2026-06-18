package com.example.moviereview.service;

import com.example.moviereview.dto.MovieCreateDto;
import com.example.moviereview.dto.MovieDto;
import com.example.moviereview.entity.Movie;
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
import org.springframework.data.jpa.domain.Specification;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie;
    private MovieCreateDto createDto;
    private UUID movieId;

    @BeforeEach
    void setUp() {
        movieId = UUID.randomUUID();
        movie = Movie.builder()
                .id(movieId)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .genre("Sci-Fi")
                .averageRating(0.0)
                .build();

        createDto = MovieCreateDto.builder()
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .genre("Sci-Fi")
                .build();
    }

    @Test
    void createMovie_ShouldSaveAndReturnMovieDto() {
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        MovieDto result = movieService.createMovie(createDto);

        assertNotNull(result);
        assertEquals(movieId, result.getId());
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void getMovieById_WhenExists_ShouldReturnMovieDto() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        MovieDto result = movieService.getMovieById(movieId);

        assertNotNull(result);
        assertEquals(movieId, result.getId());
        verify(movieRepository, times(1)).findById(movieId);
    }

    @Test
    void getMovieById_WhenNotExists_ShouldThrowResourceNotFoundException() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> movieService.getMovieById(movieId));
        verify(movieRepository, times(1)).findById(movieId);
    }

    @Test
    void updateMovie_WhenExists_ShouldUpdateAndReturnMovieDto() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        MovieCreateDto updateDto = MovieCreateDto.builder()
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseYear(2014)
                .genre("Sci-Fi")
                .build();

        MovieDto result = movieService.updateMovie(movieId, updateDto);

        assertNotNull(result);
        verify(movieRepository, times(1)).findById(movieId);
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void deleteMovie_WhenExists_ShouldDelete() {
        when(movieRepository.existsById(movieId)).thenReturn(true);
        doNothing().when(movieRepository).deleteById(movieId);

        assertDoesNotThrow(() -> movieService.deleteMovie(movieId));

        verify(movieRepository, times(1)).existsById(movieId);
        verify(movieRepository, times(1)).deleteById(movieId);
    }

    @Test
    void deleteMovie_WhenNotExists_ShouldThrowResourceNotFoundException() {
        when(movieRepository.existsById(movieId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> movieService.deleteMovie(movieId));
        verify(movieRepository, times(1)).existsById(movieId);
        verify(movieRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getAllMovies_ShouldReturnPageOfMovieDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Movie> page = new PageImpl<>(Collections.singletonList(movie));
        when(movieRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<MovieDto> result = movieService.getAllMovies("Inception", "Sci-Fi", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Inception", result.getContent().get(0).getTitle());
    }

    @Test
    void updateMovieAverageRating_ShouldRecalculateAndSave() {
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(reviewRepository.getAverageRatingForMovie(movieId)).thenReturn(4.5);
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        movieService.updateMovieAverageRating(movieId);

        assertEquals(4.5, movie.getAverageRating());
        verify(movieRepository, times(1)).findById(movieId);
        verify(reviewRepository, times(1)).getAverageRatingForMovie(movieId);
        verify(movieRepository, times(1)).save(movie);
    }
}
