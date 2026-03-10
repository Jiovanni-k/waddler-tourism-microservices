package org.example.rest.eventreservation;

import lombok.RequiredArgsConstructor;
import org.example.rest.event.Event;
import org.example.rest.event.EventNotFoundException;
import org.example.rest.event.EventRepository;
import org.example.rest.event.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EventReservationServiceImpl implements EventReservationService {

    private final EventReservationRepository repository;
    private final EventReservationMapper mapper;
    private final EventRepository eventRepository;

    @Override
    public EventReservationResponseDto create(Long eventId, EventReservationRequestDto dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        // only allow reservations on published events
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new EventReservationForbiddenActionException(
                    "Reservations can only be made for published events"
            );
        }

        // capacity check — prevent overbooking
        int requested = dto.getParticipantsCount() != null ? dto.getParticipantsCount() : 1;
        Integer currentParticipants = repository.countTotalParticipantsByEventId(eventId);
        if (currentParticipants + requested > event.getCapacityTotal()) {
            throw new EventReservationForbiddenActionException(
                    "Not enough capacity. Available spots: "
                            + (event.getCapacityTotal() - currentParticipants)
                            + ", requested: " + requested
            );
        }

        // check maxPerUser
        if (requested > event.getMaxPerUser()) {
            throw new EventReservationForbiddenActionException(
                    "Maximum participants per reservation for this event is " + event.getMaxPerUser()
            );
        }

        EventReservation reservation = mapper.toEntity(dto, event);

        // if event requires approval stay PENDING, otherwise auto-confirm
        if (!event.getRequiresApproval()) {
            reservation.setStatus(EventReservationStatus.CONFIRMED);
        }

        return mapper.toResponseDto(repository.save(reservation));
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
    public Page<EventReservationResponseDto> getAll(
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
            Pageable pageable) {

        if (!eventRepository.existsById(eventId))
            throw new EventNotFoundException(eventId);

        Specification<EventReservation> spec = Specification
                .where(EventReservationSpecification.hasEventId(eventId))
                .and(EventReservationSpecification.hasStatus(status))
                .and(EventReservationSpecification.hasEventType(eventType))
                .and(EventReservationSpecification.hasDifficultyLevel(difficultyLevel))
                .and(EventReservationSpecification.hasAgeRestriction(ageRestriction))
                .and(EventReservationSpecification.minParticipants(minParticipants))
                .and(EventReservationSpecification.maxParticipants(maxParticipants))
                .and(EventReservationSpecification.minTotalAmount(minAmount))
                .and(EventReservationSpecification.maxTotalAmount(maxAmount))
                .and(EventReservationSpecification.isWeatherDependent(weatherDependent))
                .and(EventReservationSpecification.isInsuranceRequired(insuranceRequired))
                .and(EventReservationSpecification.searchKeyword(keyword));

        return repository.findAll(spec, pageable).map(mapper::toResponseDto);
    }

    @Override
    public EventReservationResponseDto update(Long eventId, Long id, EventReservationRequestDto dto) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);

        if (reservation.getStatus() == EventReservationStatus.CANCELLED
                || reservation.getStatus() == EventReservationStatus.COMPLETED
                || reservation.getStatus() == EventReservationStatus.ATTENDED) {
            throw new EventReservationForbiddenActionException(
                    "Cannot update a reservation with status: " + reservation.getStatus().getDisplayName()
            );
        }

        // re-check capacity if participants count changed
        if (dto.getParticipantsCount() != null
                && !dto.getParticipantsCount().equals(reservation.getParticipantsCount())) {
            Event event = reservation.getEvent();
            Integer currentParticipants = repository.countTotalParticipantsByEventId(eventId);
            int availableAfterRemovingCurrent = currentParticipants - reservation.getParticipantsCount();
            if (availableAfterRemovingCurrent + dto.getParticipantsCount() > event.getCapacityTotal()) {
                throw new EventReservationForbiddenActionException(
                        "Not enough capacity for the updated participants count"
                );
            }
        }

        reservation.setEventType(dto.getEventType());
        reservation.setParticipantsCount(dto.getParticipantsCount() != null ? dto.getParticipantsCount() : reservation.getParticipantsCount());
        reservation.setTotalAmount(dto.getTotalAmount());
        reservation.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : reservation.getCurrency());
        reservation.setDiscountPercentage(dto.getDiscountPercentage());
        reservation.setAgeRestriction(dto.getAgeRestriction() != null ? dto.getAgeRestriction() : reservation.getAgeRestriction());
        reservation.setMinAge(dto.getMinAge());
        reservation.setMeetingPoint(dto.getMeetingPoint());
        reservation.setSpecialRequests(dto.getSpecialRequests());

        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto confirm(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.PENDING)
            throw new EventReservationForbiddenActionException("Only pending reservations can be confirmed");
        reservation.setStatus(EventReservationStatus.CONFIRMED);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto cancel(Long eventId, Long id, String cancellationReason) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() == EventReservationStatus.COMPLETED
                || reservation.getStatus() == EventReservationStatus.ATTENDED)
            throw new EventReservationForbiddenActionException(
                    "Cannot cancel a reservation with status: " + reservation.getStatus().getDisplayName()
            );
        if (reservation.getStatus() == EventReservationStatus.CANCELLED)
            throw new EventReservationForbiddenActionException("Reservation is already cancelled");
        reservation.setStatus(EventReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservation.setCancellationReason(cancellationReason);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto complete(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED
                && reservation.getStatus() != EventReservationStatus.ATTENDED)
            throw new EventReservationForbiddenActionException(
                    "Only confirmed or attended reservations can be completed"
            );
        reservation.setStatus(EventReservationStatus.COMPLETED);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto attend(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED)
            throw new EventReservationForbiddenActionException("Only confirmed reservations can be marked as attended");
        reservation.setStatus(EventReservationStatus.ATTENDED);
        reservation.setCheckedInAt(LocalDateTime.now());
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public EventReservationResponseDto noShow(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        if (reservation.getStatus() != EventReservationStatus.CONFIRMED)
            throw new EventReservationForbiddenActionException("Only confirmed reservations can be marked as no-show");
        reservation.setStatus(EventReservationStatus.NO_SHOW);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public void delete(Long eventId, Long id) {
        EventReservation reservation = findAndValidateOwnership(eventId, id);
        repository.delete(reservation);
    }

    // private helper — finds the reservation and verifies it belongs to the given event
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