package org.example.rest.tablereservation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/hotels/{hotelId}/table-reservations")
@RequiredArgsConstructor
@Validated
public class TableReservationController {

    private final TableReservationService service;

    @PostMapping
    public ResponseEntity<TableReservationResponseDto> create(
            @PathVariable Long hotelId,
            @Valid @RequestBody TableReservationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(hotelId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableReservationResponseDto> getById(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(hotelId, id));
    }

    @GetMapping
    public ResponseEntity<Page<TableReservationResponseDto>> getAll(
            @PathVariable Long hotelId,
            @RequestParam(required = false) TableReservationStatus status,
            @RequestParam(required = false) TableType tableType,
            @RequestParam(required = false) SpecialOccasion specialOccasion,
            @RequestParam(required = false) Integer minGuests,
            @RequestParam(required = false) Integer maxGuests,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(
                hotelId, status, tableType, specialOccasion,
                minGuests, maxGuests, from, to, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableReservationResponseDto> update(
            @PathVariable Long hotelId,
            @PathVariable Long id,
            @Valid @RequestBody TableReservationRequestDto dto) {
        return ResponseEntity.ok(service.update(hotelId, id, dto));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<TableReservationResponseDto> confirm(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.confirm(hotelId, id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<TableReservationResponseDto> cancel(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.cancel(hotelId, id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TableReservationResponseDto> complete(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.complete(hotelId, id));
    }

    @PatchMapping("/{id}/no-show")
    public ResponseEntity<TableReservationResponseDto> noShow(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.noShow(hotelId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        service.delete(hotelId, id);
        return ResponseEntity.noContent().build();
    }
}