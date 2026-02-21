package org.example.rest.reviews;

import org.springframework.data.jpa.domain.Specification;

/**
 * Utility class — static filter methods used to build dynamic WHERE clauses
 * for the reviews table.
 * Instead of writing raw SQL or hardcoded queries,
 * these methods let you mix and match filters dynamically in the service:
 */
public final class ReviewSpecifications {

    private ReviewSpecifications() {}

    /**
     * target() — filters reviews by who they belong to.
     * "Give me only reviews for this specific hotel or event."
     */
    public static Specification<Review> target(ReviewTargetType type, Long targetId) {
        return (root, query, cb) -> {
            if (type == null || targetId == null) return null;
            return cb.and(
                    cb.equal(root.get("targetType"), type),
                    cb.equal(root.get("targetId"), targetId)
            );
        };
    }

    /**
     *status() — filters reviews by their state.
     * "Give me only PUBLISHED reviews, not HIDDEN or REPORTED ones."
     */
    public static Specification<Review> status(ReviewStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }
}