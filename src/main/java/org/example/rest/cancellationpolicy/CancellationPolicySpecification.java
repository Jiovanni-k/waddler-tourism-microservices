package org.example.rest.cancellationpolicy;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class CancellationPolicySpecification {

    public static Specification<CancellationPolicy> hasHotelId(Long hotelId) {
        return (root, query, cb) -> hotelId == null ? null
                : cb.equal(root.get("hotel").get("id"), hotelId);
    }

    public static Specification<CancellationPolicy> hasName(CancellationPolicyName name) {
        return (root, query, cb) -> name == null ? null
                : cb.equal(root.get("name"), name);
    }

    public static Specification<CancellationPolicy> minRefundPercentage(BigDecimal min) {
        return (root, query, cb) -> min == null ? null
                : cb.greaterThanOrEqualTo(root.get("refundPercentage"), min);
    }

    public static Specification<CancellationPolicy> maxRefundPercentage(BigDecimal max) {
        return (root, query, cb) -> max == null ? null
                : cb.lessThanOrEqualTo(root.get("refundPercentage"), max);
    }

    public static Specification<CancellationPolicy> minDaysBeforeCheckin(Integer min) {
        return (root, query, cb) -> min == null ? null
                : cb.greaterThanOrEqualTo(root.get("daysBeforeCheckin"), min);
    }

    public static Specification<CancellationPolicy> maxDaysBeforeCheckin(Integer max) {
        return (root, query, cb) -> max == null ? null
                : cb.lessThanOrEqualTo(root.get("daysBeforeCheckin"), max);
    }
}