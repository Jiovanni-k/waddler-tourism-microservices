package org.example.rest.eventreservation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/events/{eventId}/reservations")
@RequiredArgsConstructor
@Validated
public class EventReservationController {

    private final EventReservationService service;

    @PostMapping
    public ResponseEntity<EventReservationResponseDto> create(
            @PathVariable Long eventId,
            @Valid @RequestBody EventReservationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(eventId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventReservationResponseDto> getById(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(eventId, id));
    }

    @GetMapping
    public ResponseEntity<Page<EventReservationResponseDto>> getAll(
            @PathVariable Long eventId,
            @RequestParam(required = false) EventReservationStatus status,
            @RequestParam(required = false) EventType eventType,
            @RequestParam(required = false) DifficultyLevel difficultyLevel,
            @RequestParam(required = false) AgeRestriction ageRestriction,
            @RequestParam(required = false) Integer minParticipants,
            @RequestParam(required = false) Integer maxParticipants,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) Boolean weatherDependent,
            @RequestParam(required = false) Boolean insuranceRequired,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(
                eventId, status, eventType, difficultyLevel, ageRestriction,
                minParticipants, maxParticipants, minAmount, maxAmount,
                weatherDependent, insuranceRequired, keyword, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventReservationResponseDto> update(
            @PathVariable Long eventId,
            @PathVariable Long id,
            @Valid @RequestBody EventReservationRequestDto dto) {
        return ResponseEntity.ok(service.update(eventId, id, dto));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<EventReservationResponseDto> confirm(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.confirm(eventId, id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventReservationResponseDto> cancel(
            @PathVariable Long eventId,
            @PathVariable Long id,
            @RequestParam(required = false) String cancellationReason) {
        return ResponseEntity.ok(service.cancel(eventId, id, cancellationReason));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<EventReservationResponseDto> complete(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.complete(eventId, id));
    }

    @PatchMapping("/{id}/attend")
    public ResponseEntity<EventReservationResponseDto> attend(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.attend(eventId, id));
    }

    @PatchMapping("/{id}/no-show")
    public ResponseEntity<EventReservationResponseDto> noShow(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.noShow(eventId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long eventId,
            @PathVariable Long id) {
        service.delete(eventId, id);
        return ResponseEntity.noContent().build();
    }
}