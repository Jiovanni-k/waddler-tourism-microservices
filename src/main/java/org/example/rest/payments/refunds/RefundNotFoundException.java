package org.example.rest.payments.refunds;

public class RefundNotFoundException extends RuntimeException {
    public RefundNotFoundException(Long id) {
        super("Refund with id " + id + " not found");
    }
}