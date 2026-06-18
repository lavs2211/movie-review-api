package com.example.moviereview.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieDto {
    private UUID id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    private Double averageRating;
}
