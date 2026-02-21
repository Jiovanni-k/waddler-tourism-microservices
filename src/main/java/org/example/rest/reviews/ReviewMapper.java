package org.example.rest.reviews;

/**
 * Maps between Review entity and its DTOs.
 * Static utility class — not a Spring bean, no instantiation needed.
 */
public final class ReviewMapper {

    private ReviewMapper() {}

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    public static Review toEntity(ReviewRequestDto dto) {
        if (dto == null) return null;
        Review r = new Review();
        apply(dto, r);
        return r;
    }

    /**
     * Applies fields from the request DTO onto an existing entity.
     * Used for both create (fresh entity) and update (existing entity).
     */
    public static void apply(ReviewRequestDto dto, Review r) {
        if (dto == null || r == null) return;

        r.setRating(dto.getRating());
        r.setComment(dto.getComment());
        r.setPhotos(dto.getPhotos());       // List<String> directly — no encoding needed
        r.setVisitDate(dto.getVisitDate()); // optional visit date from request
    }

    // ── Entity → Response DTO ─────────────────────────────────────────────────

    public static ReviewResponseDto toDto(Review r) {
        if (r == null) return null;

        ReviewResponseDto dto = new ReviewResponseDto();

        // Identity & relations
        dto.setId(r.getId());
        dto.setReviewerUserId(r.getReviewerUserId());
        dto.setTargetType(r.getTargetType());
        dto.setTargetId(r.getTargetId());

        // Core
        dto.setRating(r.getRating());
        dto.setComment(r.getComment());
        dto.setPhotos(r.getPhotos());       // List<String> directly — no decoding needed

        // Status & optional
        dto.setStatus(r.getStatus());
        dto.setVisitDate(r.getVisitDate());
        dto.setReplyFromManager(r.getReplyFromManager());
        dto.setReplyAt(r.getReplyAt());

        // Audit
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());

        // canEdit — not set here; populated in service layer based on ownership
        dto.setCanEdit(null);

        return dto;
    }
}