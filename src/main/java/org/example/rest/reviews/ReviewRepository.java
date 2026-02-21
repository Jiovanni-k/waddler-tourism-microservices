package org.example.rest.reviews;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    Optional<Review> findByReviewerUserIdAndTargetTypeAndTargetId(
            Long reviewerUserId, ReviewTargetType targetType, Long targetId);

    boolean existsByReviewerUserIdAndTargetTypeAndTargetId(
            Long reviewerUserId, ReviewTargetType targetType, Long targetId);

    // Used by summary() for total count per target
    long countByTargetTypeAndTargetIdAndStatus(
            ReviewTargetType targetType, Long targetId, ReviewStatus status);

    // Used by summary() for per-rating breakdown — avoids loading all reviews into memory (to avoid N+1 issue)
    long countByTargetTypeAndTargetIdAndStatusAndRating(
            ReviewTargetType targetType, Long targetId, ReviewStatus status, Integer rating);
}