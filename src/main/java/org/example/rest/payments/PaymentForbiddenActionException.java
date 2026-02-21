package org.example.rest.payments;

public class PaymentForbiddenActionException extends RuntimeException {
    public PaymentForbiddenActionException(String message) {
        super(message);
    }
}