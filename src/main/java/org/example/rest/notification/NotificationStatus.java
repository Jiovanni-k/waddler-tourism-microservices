package org.example.rest.notification;

public enum NotificationStatus {

    PENDING("Pending"),
    SENT("Sent"),
    FAILED("Failed");

    private final String displayName;

    NotificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}