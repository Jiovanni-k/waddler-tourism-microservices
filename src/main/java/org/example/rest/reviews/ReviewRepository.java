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

    long countByTargetTypeAndTargetIdAndStatus(
            ReviewTargetType targetType, Long targetId, ReviewStatus status);

    long countByTargetTypeAndTargetIdAndStatusAndRating(
            ReviewTargetType targetType, Long targetId, ReviewStatus status, Integer rating);
}