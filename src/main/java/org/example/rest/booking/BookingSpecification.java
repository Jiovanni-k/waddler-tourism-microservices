package org.example.rest.booking;


import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDateTime;

public class BookingSpecification {

    public static Specification<Booking> hasUserId(Long userId) {
        return (root, query, cb) -> userId == null ? null : cb.equal(root.get("userId"), userId);
    }

    public static Specification<Booking> hasStatus(BookingStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Booking> hasReferenceType(String type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("referenceType"), type);
    }

    public static Specification<Booking> minPrice(Double minPrice) {
        return (root, query, cb) -> minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("totalPrice"), minPrice);
    }

    public static Specification<Booking> maxPrice(Double maxPrice) {
        return (root, query, cb) -> maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("totalPrice"), maxPrice);
    }

    public static Specification<Booking> betweenDates(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> (start == null || end == null) ? null : cb.between(root.get("bookingDate"), start, end);
    }
}