package org.example.rest.eventreservation;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.event.Event;
import org.example.rest.event.EventCategory;
import org.example.rest.event.EventNotFoundException;
import org.example.rest.event.EventRepository;
import org.example.rest.event.EventStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EventReservationServiceImpl implements EventReservationService {

    private static final Logger log = LoggerFactory.getLogger(EventReservationServiceImpl.class);

    private final EventReservationRepository repository;
    private final EventReservationMapper mapper;
    private final EventRepository eventRepository;

    @Override
    public EventReservationResponseDto create(Long eventId, EventReservationRequestDto dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        if (event.getStatus() != EventStatus.PUBLISHED)
            throw new EventReservationForbiddenActionException("Reservations can only be made for published events");

        int requested = dto.getParticipantsCount() != null ? dto.getParticipantsCount() : 1;
        Integer currentParticipants = repository.countTotalParticipantsByEventId(eventId);
        if (currentParticipants + requested > event.getCapacityTotal())
            throw new EventReservationForbiddenActionException(
                    "Not enough capacity. Available spots: "
                            + (event.getCapacityTotal() - currentParticipants)
                            + ", requested: " + requested);

        if (requested > event.getMaxPerUser())
            throw new EventReservationForbiddenActionException(
                    "Maximum participants per reservation for this event is " + event.getMaxPerUser());

        EventReservation reservation = mapper.toEntity(dto, event);

        if (!event.getRequiresApproval())
            reservation.setStatus(EventReservationStatus.CONFIRMED);

        EventReservation saved = repository.save(reservation);
        log.info("Created event reservation id={} for eventId={}", saved.getId(), eventId);
        return mapper.toResponseDto(saved);
    }

    @Override
    public EventReservationResponseDto getById(Long eventId, Long id) {
        if (!eventRepository.existsById(eventId))
            throw new EventNotFoundException(eventId);
        EventReservation reservation = repository.findById(id)
                .orElseThrow(() -> new EventReservationNotFoundException(id));
        if (!reservation.getEvent().getId().equals(eventId))
            throw new EventReservationNotFoundException(id);
        return mapper.toResponseDto(reservation);
    }

    @Override
    public PagedResponse<EventReservationResponseDto> list(
            Long eventId,
            EventReservationStatus status,
            EventCategory eventCategory,
            DifficultyLevel difficultyLevel,
            AgeRestriction ageRestriction,
            Integer minParticipants,
            Integer maxParticipants,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable) {

        if (!eventRepository.existsById(eventId))
            throw new EventNotFoundException(eventId);

        Specification<EventReservation> spec = Specification
                .where(EventReservationSpecification.hasEventId(eventId))
                .and(EventReservationSpecification.hasStatus(status))
                .and(EventReservationSpecification.hasEventCategory(eventCategory))
                .and(EventReservationSpecification.hasDifficultyLevel(difficultyLevel))
                .and(EventReservationSpecification.hasAgeRestriction(ageRestriction))
                .and(EventReservationSpecification.minParticipants(minParticipants))
                .and(EventReservationSpecification.maxParticipants(maxParticipants))
                .and(EventReservationSpecification.minTotalAmount(minAmount))
                .and(EventReservationSpecification.maxTotalAmount(maxAmount));

        Page<EventReservation> page = repository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(mapper::toResponseDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public EventReservationResponseDto update(Long eventId, Long id, EventReservationRequestDto dto) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);

        if (reservation.getStatus() == EventReservationStatus.CANCELLED
                || reservation.getStatus() == EventReservationStatus.COMPLETED
                || reservation.getStatus() == EventReservationStatus.ATTENDED)
            throw new EventReservationForbiddenActionException(
                    "Cannot update a reservation with status: " + reservation.getStatus().getDisplayName());

        if (dto.getParticipantsCount() != null
                && !dto.getParticipantsCount().equals(reservation.getParticipantsCount())) {
            Event event = reservation.getEvent();
            Integer currentParticipants = repository.countTotalParticipantsByEventId(eventId);
            int availableAfterRemovingCurrent = currentParticipants - reservation.getParticipantsCount();
            if (availableAfterRemovingCurrent + dto.getParticipantsCount() > event.getCapacityTotal())
                throw new EventReservationForbiddenActionException("Not enough capacity for the updated participants count");
        }

        reservation.setParticipantsCount(dto.getParticipantsCount() != null ? dto.getParticipantsCount() : reservation.getParticipantsCount());
        reservation.setTotalAmount(dto.getTotalAmount());
        reservation.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : reservation.getCurrency());
        reservation.setAgeRestriction(dto.getAgeRestriction() != null ? dto.getAgeRestriction() : reservation.getAgeRestriction());
        reservation.setMinAge(dto.getMinAge());
        reservation.setMeetingPoint(dto.getMeetingPoint());
        reservation.setSpecialRequests(dto.getSpecialRequests());

        log.info("Updated event reservation id={}", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto confirm(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.PENDING)
            throw new EventReservationForbiddenActionException("Only pending reservations can be confirmed");
        reservation.setStatus(EventReservationStatus.CONFIRMED);
        log.info("Confirmed event reservation id={}", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto cancel(Long eventId, Long id, String cancellationReason) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() == EventReservationStatus.COMPLETED
                || reservation.getStatus() == EventReservationStatus.ATTENDED)
            throw new EventReservationForbiddenActionException(
                    "Cannot cancel a reservation with status: " + reservation.getStatus().getDisplayName());
        if (reservation.getStatus() == EventReservationStatus.CANCELLED)
            throw new EventReservationForbiddenActionException("Reservation is already cancelled");
        reservation.setStatus(EventReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservation.setCancellationReason(cancellationReason);
        log.info("Cancelled event reservation id={}", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto complete(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED
                && reservation.getStatus() != EventReservationStatus.ATTENDED)
            throw new EventReservationForbiddenActionException("Only confirmed or attended reservations can be completed");
        reservation.setStatus(EventReservationStatus.COMPLETED);
        log.info("Completed event reservation id={}", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto attend(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED)
            throw new EventReservationForbiddenActionException("Only confirmed reservations can be marked as attended");
        reservation.setStatus(EventReservationStatus.ATTENDED);
        reservation.setCheckedInAt(LocalDateTime.now());
        log.info("Marked event reservation id={} as attended", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto noShow(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED)
            throw new EventReservationForbiddenActionException("Only confirmed reservations can be marked as no-show");
        reservation.setStatus(EventReservationStatus.NO_SHOW);
        log.info("Marked event reservation id={} as no-show", id);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public void delete(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        repository.delete(reservation);
        log.info("Deleted event reservation id={}", id);
    }

    private EventReservation findAndValidateOwnership(Long eventId, Long id) {
        if (!eventRepository.existsById(eventId))
            throw new EventNotFoundException(eventId);
        EventReservation reservation = repository.findById(id)
                .orElseThrow(() -> new EventReservationNotFoundException(id));
        if (!reservation.getEvent().getId().equals(eventId))
            throw new EventReservationNotFoundException(id);
        return reservation;
    }
}