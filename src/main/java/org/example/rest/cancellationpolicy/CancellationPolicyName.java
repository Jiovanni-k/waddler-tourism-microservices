package org.example.rest.cancelationpolicy;

public enum CancellationPolicyName {
    FLEXIBLE("Flexible"),
    MODERATE("Moderate"),
    STRICT("Strict");

    private final String displayName;

    CancellationPolicyName(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}