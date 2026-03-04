package org.example.rest.events;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.rest.eventreservation.EventReservation;

import java.time.LocalDateTime;

public final class EventSpecifications {

    private EventSpecifications() {}   // prevent instantiation

    public static Specification<Event> hasCity(String city) {
        return (root, query, cb) ->
                city == null || city.isBlank()
                        ? null
                        : cb.equal(cb.lower(root.get("city")), city.toLowerCase());
    }

    public static Specification<Event> hasHotelId(Long hotelId) {
        return (root, query, cb) ->
                hotelId == null ? null : cb.equal(root.get("hotelId"), hotelId);
    }

    public static Specification<Event> hasCategory(EventCategory category) {
        return (root, query, cb) ->
                category == null ? null : cb.equal(root.get("category"), category);
    }

    public static Specification<Event> hasStatus(EventStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Event> startsAfter(LocalDateTime dateFrom) {
        return (root, query, cb) ->
                dateFrom == null ? null : cb.greaterThanOrEqualTo(root.get("startDateTime"), dateFrom);
    }

    public static Specification<Event> endsBefore(LocalDateTime dateTo) {
        return (root, query, cb) ->
                dateTo == null ? null : cb.lessThanOrEqualTo(root.get("endDateTime"), dateTo);
    }

    public static Specification<Event> minPrice(Long minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Event> maxPrice(Long maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<Event> searchQ(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return null;
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")),       like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };
    }

    public static Specification<Event> hasReservations(Boolean hasReservations) {
        return (root, query, cb) -> {
            if (hasReservations == null) return null;
            Join<Event, EventReservation> join = root.join("eventReservations", JoinType.LEFT);
            query.distinct(true);
            return hasReservations
                    ? cb.isNotNull(join.get("id"))
                    : cb.isNull(join.get("id"));
        };
    }
}