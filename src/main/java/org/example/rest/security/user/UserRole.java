package org.example.rest.security.user;

import java.util.Set;

public enum UserRole {

    USER("User") {
        @Override
        public Set<UserAuthority> getAuthorities() {
            return Set.of(
                    UserAuthority.VIEW_HOTEL,
                    UserAuthority.VIEW_EVENT,
                    UserAuthority.VIEW_REVIEW,
                    UserAuthority.CREATE_BOOKING,
                    UserAuthority.VIEW_BOOKING,
                    UserAuthority.CANCEL_BOOKING,
                    UserAuthority.CREATE_REVIEW,
                    UserAuthority.UPDATE_REVIEW,
                    UserAuthority.VIEW_EVENT_RESERVATION,
                    UserAuthority.CREATE_EVENT_RESERVATION,
                    UserAuthority.CANCEL_EVENT_RESERVATION
            );
        }
    },

    HOTEL_MANAGER("Hotel Manager") {
        @Override
        public Set<UserAuthority> getAuthorities() {
            return Set.of(
                    UserAuthority.VIEW_HOTEL,
                    UserAuthority.CREATE_HOTEL,
                    UserAuthority.UPDATE_HOTEL,
                    UserAuthority.VIEW_EVENT,
                    UserAuthority.CREATE_EVENT,
                    UserAuthority.UPDATE_EVENT,
                    UserAuthority.DELETE_EVENT,
                    UserAuthority.VIEW_BOOKING,
                    UserAuthority.CONFIRM_BOOKING,
                    UserAuthority.CANCEL_BOOKING,
                    UserAuthority.VIEW_REVIEW,
                    UserAuthority.DELETE_REVIEW,
                    UserAuthority.VIEW_EVENT_RESERVATION,
                    UserAuthority.CONFIRM_EVENT_RESERVATION,
                    UserAuthority.CANCEL_EVENT_RESERVATION
            );
        }
    },

    ADMIN("Admin") {
        @Override
        public Set<UserAuthority> getAuthorities() {
            return Set.of(UserAuthority.values());
        }
    };

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public abstract Set<UserAuthority> getAuthorities();
}