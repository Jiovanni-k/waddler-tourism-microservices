package org.example.rest.eventreservation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface EventReservationService {

    EventReservationResponseDto create(Long eventId, EventReservationRequestDto dto);

    EventReservationResponseDto getById(Long eventId, Long id);

    Page<EventReservationResponseDto> getAll(
            Long eventId,
            EventReservationStatus status,
            EventType eventType,
            DifficultyLevel difficultyLevel,
            AgeRestriction ageRestriction,
            Integer minParticipants,
            Integer maxParticipants,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Boolean weatherDependent,
            Boolean insuranceRequired,
            String keyword,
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