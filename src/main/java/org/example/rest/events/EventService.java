package org.example.rest.events;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface EventService {

    EventResponseDto createEvent(Long hotelId, Long createdBy, EventRequestDto request);

    EventResponseDto updateEvent(Long eventId, EventRequestDto request);

    EventResponseDto publish(Long eventId);

    EventResponseDto cancel(Long eventId);

    void delete(Long eventId);

    EventResponseDto getById(Long eventId);

    PagedResponse<EventResponseDto> list(
            String        city,
            Long          hotelId,
            EventCategory category,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Long          minPrice,
            Long          maxPrice,
            String        q,
            EventStatus   status,
            Boolean       hasReservations,
            Pageable      pageable
    );
}