package org.example.rest.reviews;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class ReviewRequestDto {

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    private String comment;

    private List<String> photos; // optional

    // optional: for hotel/event date (service can set it)
    // private Instant visitDate;

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public List<String> getPhotos() { return photos; }
    public void setPhotos(List<String> photos) { this.photos = photos; }
}