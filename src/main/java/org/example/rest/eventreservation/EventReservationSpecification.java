package org.example.rest.eventreservation;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class EventReservationSpecification {

    // always applied since we are nested under /events/{eventId}
    public static Specification<EventReservation> hasEventId(Long eventId) {
        return (root, query, cb) -> eventId == null ? null
                : cb.equal(root.get("event").get("id"), eventId);
    }

    public static Specification<EventReservation> hasStatus(EventReservationStatus status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<EventReservation> hasEventType(EventType eventType) {
        return (root, query, cb) -> eventType == null ? null
                : cb.equal(root.get("eventType"), eventType);
    }

    public static Specification<EventReservation> hasDifficultyLevel(DifficultyLevel difficultyLevel) {
        return (root, query, cb) -> difficultyLevel == null ? null
                : cb.equal(root.get("difficultyLevel"), difficultyLevel);
    }

    public static Specification<EventReservation> hasAgeRestriction(AgeRestriction ageRestriction) {
        return (root, query, cb) -> ageRestriction == null ? null
                : cb.equal(root.get("ageRestriction"), ageRestriction);
    }

    public static Specification<EventReservation> minParticipants(Integer minParticipants) {
        return (root, query, cb) -> minParticipants == null ? null
                : cb.greaterThanOrEqualTo(root.get("participantsCount"), minParticipants);
    }

    public static Specification<EventReservation> maxParticipants(Integer maxParticipants) {
        return (root, query, cb) -> maxParticipants == null ? null
                : cb.lessThanOrEqualTo(root.get("participantsCount"), maxParticipants);
    }

    public static Specification<EventReservation> minTotalAmount(BigDecimal minAmount) {
        return (root, query, cb) -> minAmount == null ? null
                : cb.greaterThanOrEqualTo(root.get("totalAmount"), minAmount);
    }

    public static Specification<EventReservation> maxTotalAmount(BigDecimal maxAmount) {
        return (root, query, cb) -> maxAmount == null ? null
                : cb.lessThanOrEqualTo(root.get("totalAmount"), maxAmount);
    }

    public static Specification<EventReservation> isWeatherDependent(Boolean weatherDependent) {
        return (root, query, cb) -> weatherDependent == null ? null
                : cb.equal(root.get("weatherDependent"), weatherDependent);
    }

    public static Specification<EventReservation> isInsuranceRequired(Boolean insuranceRequired) {
        return (root, query, cb) -> insuranceRequired == null ? null
                : cb.equal(root.get("insuranceRequired"), insuranceRequired);
    }

    public static Specification<EventReservation> searchKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String like = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("guideName")), like),
                    cb.like(cb.lower(root.get("meetingPoint")), like),
                    cb.like(cb.lower(root.get("specialRequests")), like)
            );
        };
    }
}