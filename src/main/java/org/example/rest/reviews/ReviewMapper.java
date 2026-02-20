package org.example.rest.reviews;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ReviewMapper {

    private ReviewMapper() {}

    public static Review toEntity(ReviewRequestDto dto) {
        if (dto == null) return null;
        Review r = new Review();
        apply(dto, r);
        return r;
    }

    public static void apply(ReviewRequestDto dto, Review r) {
        if (dto == null || r == null) return;

        r.setRating(dto.getRating());
        r.setComment(dto.getComment());
        r.setPhotos(encodePhotos(dto.getPhotos()));
    }

    public static ReviewResponseDto toDto(Review r) {
        if (r == null) return null;

        ReviewResponseDto dto = new ReviewResponseDto();
        dto.setId(r.getId());
        dto.setReviewerUserId(r.getReviewerUserId());
        dto.setTargetType(r.getTargetType());
        dto.setTargetId(r.getTargetId());

        dto.setRating(r.getRating());
        dto.setComment(r.getComment());
        dto.setPhotos(decodePhotos(r.getPhotos()));

        dto.setStatus(r.getStatus());
        dto.setVisitDate(r.getVisitDate());
        dto.setReplyFromManager(r.getReplyFromManager());
        dto.setReplyAt(r.getReplyAt());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());

        return dto;
    }

    private static String encodePhotos(List<String> photos) {
        if (photos == null || photos.isEmpty()) return null;
        return photos.stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(","));
    }

    private static List<String> decodePhotos(String photos) {
        if (photos == null || photos.isBlank()) return Collections.emptyList();
        return Arrays.stream(photos.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
    }
}