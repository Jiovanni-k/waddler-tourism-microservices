package org.example.rest.reviews;

public class AlreadyReviewedException extends RuntimeException {
    public AlreadyReviewedException() {
        super("You already reviewed this target.");
    }
}