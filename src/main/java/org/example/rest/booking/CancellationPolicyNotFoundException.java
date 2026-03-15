package org.example.rest.booking;

public class CancellationPolicyNotFoundException extends RuntimeException {
    public CancellationPolicyNotFoundException(Long id) {
        super("Cancellation policy with id " + id + " not found");
    }
}