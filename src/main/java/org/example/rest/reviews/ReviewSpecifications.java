package org.example.rest.reviews;

import org.springframework.data.jpa.domain.Specification;

public class ReviewSpecifications {

    private ReviewSpecifications() {}

    public static Specification<Review> target(ReviewTargetType type, Long targetId) {
        return (root, query, cb) -> {
            if (type == null || targetId == null) return cb.conjunction();
            return cb.and(
                    cb.equal(root.get("targetType"), type),
                    cb.equal(root.get("targetId"), targetId)
            );
        };
    }

    public static Specification<Review> status(ReviewStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Review> reviewer(Long reviewerUserId) {
        return (root, query, cb) -> reviewerUserId == null ? cb.conjunction() : cb.equal(root.get("reviewerUserId"), reviewerUserId);
    }
}