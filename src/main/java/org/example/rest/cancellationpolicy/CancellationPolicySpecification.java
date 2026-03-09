package org.example.rest.cancellationpolicy;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class CancellationPolicySpecification {

    // filter by policy name (FLEXIBLE, MODERATE, STRICT)
    public static Specification<CancellationPolicy> hasName(CancellationPolicyName name) {
        return (root, query, cb) -> name == null ? null : cb.equal(root.get("name"), name);
    }

    // filter by minimum days before check-in
    public static Specification<CancellationPolicy> minDaysBeforeCheckin(Integer minDays) {
        return (root, query, cb) -> minDays == null ? null
                : cb.greaterThanOrEqualTo(root.get("daysBeforeCheckin"), minDays);
    }

    // filter by maximum days before check-in
    public static Specification<CancellationPolicy> maxDaysBeforeCheckin(Integer maxDays) {
        return (root, query, cb) -> maxDays == null ? null
                : cb.lessThanOrEqualTo(root.get("daysBeforeCheckin"), maxDays);
    }

    // filter by minimum refund percentage
    public static Specification<CancellationPolicy> minRefundPercentage(BigDecimal minRefund) {
        return (root, query, cb) -> minRefund == null ? null
                : cb.greaterThanOrEqualTo(root.get("refundPercentage"), minRefund);
    }

    // filter by maximum refund percentage
    public static Specification<CancellationPolicy> maxRefundPercentage(BigDecimal maxRefund) {
        return (root, query, cb) -> maxRefund == null ? null
                : cb.lessThanOrEqualTo(root.get("refundPercentage"), maxRefund);
    }

    // search by keyword in description
    public static Specification<CancellationPolicy> descriptionContains(String keyword) {
        return (root, query, cb) -> keyword == null || keyword.isBlank() ? null
                : cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%");
    }
}