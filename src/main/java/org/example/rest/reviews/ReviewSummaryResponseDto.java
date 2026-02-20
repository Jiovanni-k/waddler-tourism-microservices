package org.example.rest.reviews;

import java.util.Map;

public class ReviewSummaryResponseDto {

    private Double avgRating;
    private Long count;
    private Map<Integer, Long> breakdown; // 1..5 -> count

    public ReviewSummaryResponseDto() {}

    public ReviewSummaryResponseDto(Double avgRating, Long count, Map<Integer, Long> breakdown) {
        this.avgRating = avgRating;
        this.count = count;
        this.breakdown = breakdown;
    }

    public Double getAvgRating() { return avgRating; }
    public void setAvgRating(Double avgRating) { this.avgRating = avgRating; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }

    public Map<Integer, Long> getBreakdown() { return breakdown; }
    public void setBreakdown(Map<Integer, Long> breakdown) { this.breakdown = breakdown; }
}