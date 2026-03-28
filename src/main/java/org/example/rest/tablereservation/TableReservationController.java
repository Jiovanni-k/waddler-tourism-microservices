package org.example.rest.tablereservation;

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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TableReservationResponseDto> create(
            @PathVariable Long hotelId,
            @Valid @RequestBody TableReservationRequestDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(hotelId, userId, dto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TableReservationResponseDto> getById(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(hotelId, id));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PagedResponse<TableReservationResponseDto>> list(
            @PathVariable Long hotelId,
            @RequestParam(required = false) TableReservationStatus status,
            @RequestParam(required = false) TableType tableType,
            @RequestParam(required = false) SpecialOccasion specialOccasion,
            @RequestParam(required = false) Integer minGuests,
            @RequestParam(required = false) Integer maxGuests,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            @RequestParam(required = false) String tableNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reservationDateTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(service.list(
                hotelId, status, tableType, specialOccasion,
                minGuests, maxGuests, from, to, tableNumber, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TableReservationResponseDto> update(
            @PathVariable Long hotelId,
            @PathVariable Long id,
            @Valid @RequestBody TableReservationRequestDto dto) {
        return ResponseEntity.ok(service.update(hotelId, id, dto));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('HOTEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TableReservationResponseDto> confirm(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.confirm(hotelId, id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TableReservationResponseDto> cancel(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.cancel(hotelId, id));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('HOTEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TableReservationResponseDto> complete(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.complete(hotelId, id));
    }

    @PatchMapping("/{id}/no-show")
    @PreAuthorize("hasRole('HOTEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TableReservationResponseDto> noShow(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.noShow(hotelId, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        service.delete(hotelId, id);
        return ResponseEntity.noContent().build();
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}