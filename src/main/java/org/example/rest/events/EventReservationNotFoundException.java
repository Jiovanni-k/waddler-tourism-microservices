package org.example.rest.events;

import org.example.rest.ErrorMessages;

public class EventReservationNotFoundException extends RuntimeException {
    public EventReservationNotFoundException(Long id) {
        super(ErrorMessages.eventReservationNotFound(id));
    }
}