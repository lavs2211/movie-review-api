package com.example.moviereview.controller;

import com.example.moviereview.dto.MovieCreateDto;
import com.example.moviereview.entity.Movie;
import com.example.moviereview.repository.MovieRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie savedMovie;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();

        Movie movie = Movie.builder()
                .title("The Dark Knight")
                .director("Christopher Nolan")
                .releaseYear(2008)
                .genre("Action")
                .build();
        savedMovie = movieRepository.save(movie);
    }

    @Test
    void createMovie_ShouldReturn201AndCreatedMovie() throws Exception {
        MovieCreateDto createDto = MovieCreateDto.builder()
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseYear(2014)
                .genre("Sci-Fi")
                .build();

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2014)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")))
                .andExpect(jsonPath("$.averageRating", is(0.0)));
    }

    @Test
    void createMovie_WithInvalidPayload_ShouldReturn400() throws Exception {
        MovieCreateDto invalidDto = MovieCreateDto.builder()
                .title("") // Blank title is invalid
                .director("Christopher Nolan")
                .releaseYear(3000) // Far future is invalid (Max: 2035)
                .genre("Sci-Fi")
                .build();

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.validationErrors.title", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.releaseYear", notNullValue()));
    }

    @Test
    void getMovieById_ShouldReturn200AndMovie() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", savedMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedMovie.getId().toString())))
                .andExpect(jsonPath("$.title", is("The Dark Knight")));
    }

    @Test
    void getMovieById_WhenNotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateMovie_ShouldReturn200AndUpdatedMovie() throws Exception {
        MovieCreateDto updateDto = MovieCreateDto.builder()
                .title("The Dark Knight Rises")
                .director("Christopher Nolan")
                .releaseYear(2012)
                .genre("Action")
                .build();

        mockMvc.perform(put("/api/movies/{id}", savedMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Dark Knight Rises")))
                .andExpect(jsonPath("$.releaseYear", is(2012)));
    }

    @Test
    void deleteMovie_ShouldReturn204AndRemoveMovie() throws Exception {
        mockMvc.perform(delete("/api/movies/{id}", savedMovie.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/{id}", savedMovie.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllMovies_ShouldReturnPageOfMovies() throws Exception {
        mockMvc.perform(get("/api/movies")
                        .param("title", "Dark")
                        .param("genre", "Action")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "title,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("The Dark Knight")));
    }
}
