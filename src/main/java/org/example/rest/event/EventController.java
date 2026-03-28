package org.example.rest.event;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping("/hotels/{hotelId}/events")
    public ResponseEntity<PagedResponse<EventResponseDto>> listEventsByHotel(
            @PathVariable Long hotelId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) Boolean hasReservations,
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

    @PostMapping("/hotels/{hotelId}/events")
    @PreAuthorize("hasAuthority('CREATE_EVENT')")
    public ResponseEntity<EventResponseDto> createEvent(
            @PathVariable Long hotelId,
            @Valid @RequestBody EventRequestDto dto
    ) {
        Long createdBy = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(createdBy)) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(hotelId, createdBy, dto));
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_EVENT')")
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDto dto
    ) {
        Long managerId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(eventService.updateEvent(id, managerId, dto));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_EVENT')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        Long managerId = SecurityUtil.getCurrentUserId();
        eventService.delete(id, managerId);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('UPDATE_EVENT')")
    public ResponseEntity<EventResponseDto> publishEvent(@PathVariable Long id) {
        Long managerId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(eventService.publish(id, managerId));
    }


    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('UPDATE_EVENT')")
    public ResponseEntity<EventResponseDto> cancelEvent(@PathVariable Long id) {
        Long managerId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(eventService.cancel(id, managerId));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}