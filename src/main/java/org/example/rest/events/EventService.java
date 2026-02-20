package org.example.rest.events;

import org.springframework.data.domain.Pageable;
import org.example.rest.PagedResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface EventService {
    EventResponseDto createEvent(Long hotelId, Long createdBy, EventRequestDto dto);

    EventResponseDto updateEvent(Long eventId, EventRequestDto dto);

    EventResponseDto publish(Long eventId);

    EventResponseDto cancel(Long eventId);

    void delete(Long eventId);

    EventResponseDto getById(Long eventId);

    PagedResponse<EventResponseDto> list(
            String city,
            Long hotelId,
            EventCategory category,
            OffsetDateTime dateFrom,
            OffsetDateTime dateTo,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String q,
            EventStatus status,
            Pageable pageable
    );
}