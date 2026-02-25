package org.example.rest.events;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    @Query("SELECT AVG(review.rating) FROM Review review WHERE review.event.id = :eventId")
    Double getAvgRating(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(review) FROM Review review WHERE review.event.id = :eventId")
    Long getReviewsCount(@Param("eventId") Long eventId);
}