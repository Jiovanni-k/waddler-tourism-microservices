package org.example.rest.notification;

public enum NotificationType {

    BOOKING_CONFIRMED("Booking Confirmed"),
    BOOKING_CANCELLED("Booking Cancelled"),
    PAYMENT_SUCCEEDED("Payment Succeeded"),
    PAYMENT_FAILED("Payment Failed"),
    EVENT_RESERVED("Event Reserved"),
    EVENT_CANCELLED("Event Cancelled");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}