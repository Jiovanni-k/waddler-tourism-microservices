package org.example.rest.events;

public class EventReservationNotFoundException extends RuntimeException {
    public EventReservationNotFoundException(Long id) {
        super("Event reservation not found with id: " + id);
    }
}