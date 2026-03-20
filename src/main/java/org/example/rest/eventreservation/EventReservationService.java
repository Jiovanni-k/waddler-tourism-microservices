package org.example.rest.eventreservation;

import org.example.rest.PagedResponse;
import org.example.rest.event.EventCategory;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface EventReservationService {

    EventReservationResponseDto create(Long eventId, EventReservationRequestDto dto);

    EventReservationResponseDto getById(Long eventId, Long id);

    PagedResponse<EventReservationResponseDto> list(
            Long eventId,
            EventReservationStatus status,
            EventCategory eventCategory,
            DifficultyLevel difficultyLevel,
            AgeRestriction ageRestriction,
            Integer minParticipants,
            Integer maxParticipants,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable
    );

    EventReservationResponseDto update(Long eventId, Long id, EventReservationRequestDto dto);

    EventReservationResponseDto confirm(Long eventId, Long id);

    EventReservationResponseDto cancel(Long eventId, Long id, String cancellationReason);

    EventReservationResponseDto complete(Long eventId, Long id);

    EventReservationResponseDto attend(Long eventId, Long id);

    EventReservationResponseDto noShow(Long eventId, Long id);

    void delete(Long eventId, Long id);
}