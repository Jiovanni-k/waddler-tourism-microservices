package org.example.rest.cancellationpolicy;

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