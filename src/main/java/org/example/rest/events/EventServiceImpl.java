package org.example.rest.events;

import org.example.rest.PagedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EventServiceImpl implements EventService {

    private static final Logger log = LoggerFactory.getLogger(EventServiceImpl.class);

    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional
    public EventResponseDto createEvent(Long hotelId, Long createdBy, EventRequestDto request) {
        validateTime(request.getStartDateTime(), request.getEndDateTime());

        Event event = EventMapper.toEntity(request);
        event.setHotelId(hotelId);
        event.setCreatedBy(createdBy);
        // status defaults to DRAFT on the entity field — no @PrePersist needed

        Event saved = eventRepository.save(event);
        log.info("Created event id={} for hotelId={}", saved.getId(), hotelId);
        return withRatings(saved);
    }

    @Override
    @Transactional
    public EventResponseDto updateEvent(Long eventId, EventRequestDto request) {
        Event event = findOrThrow(eventId);

        if (event.getStatus() == EventStatus.CANCELLED
                || event.getStatus() == EventStatus.ENDED
                || event.getStatus() == EventStatus.ARCHIVED) {
            throw new IllegalArgumentException("Cannot update an event in status: " + event.getStatus());
        }

        if (request.getStartDateTime() != null && request.getEndDateTime() != null) {
            validateTime(request.getStartDateTime(), request.getEndDateTime());
        }

        EventMapper.applyChanges(request, event);
        Event saved = eventRepository.save(event);
        log.info("Updated event id={}", eventId);
        return withRatings(saved);
    }

    @Override
    @Transactional
    public EventResponseDto publish(Long eventId) {
        Event event = findOrThrow(eventId);

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT events can be published");
        }

        event.setStatus(EventStatus.PUBLISHED);
        log.info("Published event id={}", eventId);
        return withRatings(eventRepository.save(event));
    }

    @Override
    @Transactional
    public EventResponseDto cancel(Long eventId) {
        Event event = findOrThrow(eventId);

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalArgumentException("Only PUBLISHED events can be cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        log.info("Cancelled event id={}", eventId);
        return withRatings(eventRepository.save(event));
    }

    @Override
    @Transactional
    public void delete(Long eventId) {
        Event event = findOrThrow(eventId);
        eventRepository.delete(event);
        log.info("Deleted event id={}", eventId);
    }

    @Override
    public EventResponseDto getById(Long eventId) {
        return withRatings(findOrThrow(eventId));
    }

    @Override
    public PagedResponse<EventResponseDto> list(String city, Long hotelId, EventCategory category,
                                                LocalDateTime dateFrom, LocalDateTime dateTo,
                                                Long minPrice, Long maxPrice,
                                                String q, EventStatus status,
                                                Pageable pageable) {

        Specification<Event> spec = Specification
                .where(EventSpecifications.hasCity(city))
                .and(EventSpecifications.hasHotelId(hotelId))
                .and(EventSpecifications.hasCategory(category))
                .and(EventSpecifications.startsAfter(dateFrom))
                .and(EventSpecifications.endsBefore(dateTo))
                .and(EventSpecifications.minPrice(minPrice))
                .and(EventSpecifications.maxPrice(maxPrice))
                .and(EventSpecifications.searchQ(q))
                .and(EventSpecifications.hasStatus(status));

        Page<Event> page = eventRepository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(this::withRatings).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /** Fetches event by id or throws a clean 404 exception. */
    private Event findOrThrow(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    /**
     * Builds the response DTO and populates avgRating + reviewsCount
     * by querying the reviews table — these are never stored on the entity.
     */
    private EventResponseDto withRatings(Event event) {
        Double avgRating    = eventRepository.getAvgRating(event.getId());
        Long   reviewsCount = eventRepository.getReviewsCount(event.getId());
        return EventMapper.toResponseWithRatings(event, avgRating, reviewsCount);
    }

    /** Validates that end is strictly after start. */
    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return;
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("endDateTime must be after startDateTime");
        }
    }
}