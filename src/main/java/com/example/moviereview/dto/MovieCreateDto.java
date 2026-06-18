package com.example.moviereview.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieCreateDto {

    @NotBlank(message = "Movie title cannot be blank")
    private String title;

    @NotBlank(message = "Director cannot be blank")
    private String director;

    @NotNull(message = "Release year is required")
    @Min(value = 1888, message = "Release year must be at least 1888")
    @Max(value = 2035, message = "Release year cannot be in the far future")
    private Integer releaseYear;

    private String genre;
}
