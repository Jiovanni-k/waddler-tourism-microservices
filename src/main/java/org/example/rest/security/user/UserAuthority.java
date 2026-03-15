package org.example.rest.security.user;

public enum UserAuthority {

    VIEW_HOTEL,
    CREATE_HOTEL,
    UPDATE_HOTEL,
    DELETE_HOTEL,

    VIEW_BOOKING,
    CREATE_BOOKING,
    UPDATE_BOOKING,
    DELETE_BOOKING,
    CONFIRM_BOOKING,
    CANCEL_BOOKING,
    MANAGE_BOOKING_POLICY, // I (jio) have added this here to allow the endpoint that i have added
                            // in the cancelation

    VIEW_EVENT,
    CREATE_EVENT,
    UPDATE_EVENT,
    DELETE_EVENT,

    VIEW_REVIEW,
    CREATE_REVIEW,
    UPDATE_REVIEW,
    DELETE_REVIEW,

    VIEW_EVENT_RESERVATION,
    CREATE_EVENT_RESERVATION,
    UPDATE_EVENT_RESERVATION,
    DELETE_EVENT_RESERVATION,
    CONFIRM_EVENT_RESERVATION,
    CANCEL_EVENT_RESERVATION,

    VIEW_USER,
    UPDATE_USER,
    DELETE_USER,
    SUSPEND_USER
}