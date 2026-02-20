package org.example.rest.events;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.example.rest.PagedResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository repo;

    public EventServiceImpl(EventRepository repo) {
        this.repo = repo;
    }

    @Override
    public EventResponseDto createEvent(Long hotelId, Long createdBy, EventRequestDto dto) {
        validateTime(dto.getStartDateTime(), dto.getEndDateTime());
        Event e = EventMapper.toEntity(dto);
        e.setHotelId(hotelId);
        e.setCreatedBy(createdBy);
        // status default handled by @PrePersist if null
        Event saved = repo.save(e);
        return EventMapper.toDto(saved);
    }

    @Override
    public EventResponseDto updateEvent(Long eventId, EventRequestDto dto) {
        Event e = repo.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));

        if (e.getStatus() == EventStatus.CANCELLED || e.getStatus() == EventStatus.ENDED || e.getStatus() == EventStatus.ARCHIVED) {
            throw new IllegalArgumentException("Cannot update an event in status: " + e.getStatus());
        }

        if (dto.getStartDateTime() != null && dto.getEndDateTime() != null) {
            validateTime(dto.getStartDateTime(), dto.getEndDateTime());
        }

        EventMapper.apply(dto, e);
        Event saved = repo.save(e);
        return EventMapper.toDto(saved);
    }

    @Override
    public EventResponseDto publish(Long eventId) {
        Event e = repo.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        if (e.getStatus() != EventStatus.DRAFT) throw new IllegalArgumentException("Only DRAFT can be published");
        e.setStatus(EventStatus.PUBLISHED);
        return EventMapper.toDto(repo.save(e));
    }

    @Override
    public EventResponseDto cancel(Long eventId) {
        Event e = repo.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        if (e.getStatus() != EventStatus.PUBLISHED) throw new IllegalArgumentException("Only PUBLISHED can be cancelled");
        e.setStatus(EventStatus.CANCELLED);
        return EventMapper.toDto(repo.save(e));
    }

    @Override
    public void delete(Long eventId) {
        Event e = repo.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        repo.delete(e);
    }

    @Override
    public EventResponseDto getById(Long eventId) {
        Event e = repo.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        return EventMapper.toDto(e);
    }

    @Override
    public PagedResponse<EventResponseDto> list(String city, Long hotelId, EventCategory category,
                                                OffsetDateTime dateFrom, OffsetDateTime dateTo,
                                                BigDecimal minPrice, BigDecimal maxPrice,
                                                String q, EventStatus status,
                                                Pageable pageable) {

        Specification<Event> spec = Specification.where(EventSpecifications.hasCity(city))
                .and(EventSpecifications.hasHotelId(hotelId))
                .and(EventSpecifications.hasCategory(category))
                .and(EventSpecifications.startsAfter(dateFrom))
                .and(EventSpecifications.endsBefore(dateTo))
                .and(EventSpecifications.minPrice(minPrice))
                .and(EventSpecifications.maxPrice(maxPrice))
                .and(EventSpecifications.searchQ(q))
                .and(EventSpecifications.hasStatus(status));

        Page<Event> page = repo.findAll(spec, pageable);
        Page<EventResponseDto> dtoPage = page.map(EventMapper::toDto);

        return new PagedResponse<>(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isLast()
        );
    }

    private void validateTime(OffsetDateTime start, OffsetDateTime end) {
        if (start == null || end == null) return;
        if (!end.isAfter(start)) throw new IllegalArgumentException("endDateTime must be after startDateTime");
    }
}