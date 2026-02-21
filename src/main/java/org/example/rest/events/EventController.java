package org.example.rest.events;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.rest.PagedResponse;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    // Constructor injection — preferred over @Autowired for testability and immutability
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * GET /events?page=0&size=10&...
     * List events with optional filters and pagination.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<EventResponseDto>> listEvents(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDateTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<EventResponseDto> result = eventService.list(
                city, hotelId, category, dateFrom, dateTo,
                minPrice, maxPrice, q, status, pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * GET /events/{id}
     * Get a single event by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    /**
     * POST /events?hotelId=1&createdBy=1
     * Create a new event.
     * hotelId and createdBy are passed as query params — they are not part of the event body,
     * they come from the authenticated session/context (TODO: replace with security principal later).
     */
    @PostMapping
    public ResponseEntity<EventResponseDto> createEvent(
            @RequestParam Long hotelId,
            @RequestParam Long createdBy,
            @Valid @RequestBody EventRequestDto dto
    ) {
        EventResponseDto created = eventService.createEvent(hotelId, createdBy, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /events/{id}
     * Update an existing event.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDto dto
    ) {
        return ResponseEntity.ok(eventService.updateEvent(id, dto));
    }

    /**
     * DELETE /events/{id}
     * Delete an event.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /events/{id}/publish
     * Publish a DRAFT event.
     */
    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponseDto> publishEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.publish(id));
    }

    /**
     * PATCH /events/{id}/cancel
     * Cancel a PUBLISHED event.
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponseDto> cancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.cancel(id));
    }
}