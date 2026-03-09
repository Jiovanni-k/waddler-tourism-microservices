package org.example.rest.eventreservation;

public enum EventType {
    PARTY("Party"),
    CONCERT("Concert"),
    WORKSHOP("Workshop"),
    TOUR("Tour"),
    TRIP("Trip"),
    ADVENTURE("Adventure"),
    CULTURAL("Cultural"),
    SPORTS("Sports"),
    FOOD_TASTING("Food Tasting"),
    WEDDING("Wedding"),
    CONFERENCE("Conference"),
    FAMILY("Family"),
    KIDS("Kids"),
    OTHER("Other");

    private final String displayName;

    EventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}