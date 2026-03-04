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

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/hotels/{hotelId}/events")
    public ResponseEntity<PagedResponse<EventResponseDto>> listEventsByHotel(
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) Boolean hasReservations, // ADD
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDateTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir

    ) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(eventService.list(null, hotelId, null, null, null, null, null, null, null, hasReservations, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    @PostMapping
    public ResponseEntity<EventResponseDto> createEvent(
            @RequestParam Long hotelId,
            @RequestParam Long createdBy,  // TODO: replace with security principal
            @Valid @RequestBody EventRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(hotelId, createdBy, dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDto dto
    ) {
        return ResponseEntity.ok(eventService.updateEvent(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponseDto> publishEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.publish(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponseDto> cancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.cancel(id));
    }


    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}