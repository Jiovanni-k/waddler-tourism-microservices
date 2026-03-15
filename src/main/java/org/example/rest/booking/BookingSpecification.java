package org.example.rest.booking;

import org.springframework.data.jpa.domain.Specification;

public class BookingSpecification {

    public static Specification<Booking> hasUserId(Long userId) {
        return (root, query, cb) -> userId == null ? null
                : cb.equal(root.get("userId"), userId);
    }

    public static Specification<Booking> hasStatus(BookingStatus status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Booking> hasHotelId(Long hotelId) {
        return (root, query, cb) -> hotelId == null ? null
                : cb.equal(root.get("hotelId"), hotelId);
    }

    public static Specification<Booking> minPrice(Double minPrice) {
        return (root, query, cb) -> minPrice == null ? null
                : cb.greaterThanOrEqualTo(root.get("totalPrice"), minPrice);
    }

    public static Specification<Booking> maxPrice(Double maxPrice) {
        return (root, query, cb) -> maxPrice == null ? null
                : cb.lessThanOrEqualTo(root.get("totalPrice"), maxPrice);
    }

    // filter by the embedded policy name (FLEXIBLE, MODERATE, STRICT, NON_REFUNDABLE)
    public static Specification<Booking> hasCancellationPolicyName(CancellationPolicyName policyName) {
        return (root, query, cb) -> policyName == null ? null
                : cb.equal(root.get("cancellationPolicyName"), policyName);
    }
}