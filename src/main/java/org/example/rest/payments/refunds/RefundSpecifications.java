package org.example.rest.payments.refunds;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RefundSpecifications {

    public static Specification<Refund> hasPaymentId(Long paymentId) {
        return (root, query, cb) -> paymentId == null ? null : cb.equal(root.get("payment").get("paymentId"), paymentId);
    }

    public static Specification<Refund> hasStatus(RefundStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Refund> minAmount(BigDecimal min) {
        return (root, query, cb) -> min == null ? null : cb.greaterThanOrEqualTo(root.get("amount"), min);
    }

    public static Specification<Refund> maxAmount(BigDecimal max) {
        return (root, query, cb) -> max == null ? null : cb.lessThanOrEqualTo(root.get("amount"), max);
    }

    public static Specification<Refund> betweenDates(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> (start == null || end == null) ? null : cb.between(root.get("createdAt"), start, end);
    }
}