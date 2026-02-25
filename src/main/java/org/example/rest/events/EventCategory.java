package org.example.rest.events;

public enum EventCategory {

    CONCERT("Concert"),
    TRIP("Trip"),
    TOUR("Tour"),
    WORKSHOP("Workshop"),
    KIDS("Kids"),
    FOOD("Food & Drinks"),
    CULTURE("Culture");

    private final String displayName;

    EventCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}