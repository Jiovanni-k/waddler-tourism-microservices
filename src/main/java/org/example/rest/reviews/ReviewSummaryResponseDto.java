package org.example.rest.reviews;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class ReviewSummaryResponseDto {

    private Double avgRating;
    private Long count;
    private Map<Integer, Long> breakdown; // 1..5 -> count
}

/**
 * Response DTO for the review summary endpoint (GET /hotels/{id}/reviews/summary).
 * Holds aggregated data for a hotel or event — not individual reviews.
 * The frontend uses this to render the star rating widget with the breakdown bars.
 */