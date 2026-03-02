package org.example.rest.user;

public enum UserRole {

    GUEST("Guest"),
    USER("User"),
    HOTEL_MANAGER("Hotel Manager"),
    ADMIN("Admin");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
