package org.example.rest.notification;

public enum NotificationRelatedType {

    BOOKING("Booking"),
    PAYMENT("Payment"),
    EVENT_RESERVATION("Event Reservation");

    private final String displayName;

    NotificationRelatedType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}