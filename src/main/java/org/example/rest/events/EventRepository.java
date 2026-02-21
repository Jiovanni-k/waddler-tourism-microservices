package org.example.rest.events;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    // avgRating and reviewsCount are NOT stored on the Event entity.
    // They are calculated fresh from the reviews table on every request.
    // "review" is just an alias for the Review entity in the query — like a nickname.

    @Query("SELECT AVG(review.rating) FROM Review review WHERE review.event.id = :eventId")
    Double getAvgRating(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(review) FROM Review review WHERE review.event.id = :eventId")
    Long getReviewsCount(@Param("eventId") Long eventId);
}