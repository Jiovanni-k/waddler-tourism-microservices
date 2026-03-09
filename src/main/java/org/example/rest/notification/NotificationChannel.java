package org.example.rest.notification;

public enum NotificationChannel {

    EMAIL("Email"),
    SMS("SMS"),         // future
    PUSH("Push");       // future

    private final String displayName;

    NotificationChannel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}