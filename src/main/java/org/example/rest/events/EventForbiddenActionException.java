package org.example.rest.events;

public class EventForbiddenActionException extends RuntimeException {
    public EventForbiddenActionException(String message) {
        super(message);
    }
}