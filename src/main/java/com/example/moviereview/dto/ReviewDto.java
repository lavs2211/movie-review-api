package com.example.moviereview.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDto {
    private UUID id;
    private UUID movieId;
    private String reviewerName;
    private Integer rating;
    private String commentary;
    private LocalDateTime createdAt;
}
