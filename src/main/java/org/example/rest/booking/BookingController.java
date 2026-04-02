package org.example.rest.booking;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {

    private final BookingService service;
    private final HotelRepository hotelRepository;

    private static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "id",
            "bookingDate",
            "checkInDate",
            "checkOutDate",
            "totalPrice",
            "status"
    );

    @PreAuthorize("hasAuthority('CREATE_BOOKING')")
    @PostMapping
    public ResponseEntity<BookingResponseDto> create(@Valid @RequestBody BookingRequestDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(userId)) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto, userId));
    }

    @PreAuthorize("hasAuthority('VIEW_BOOKING')")
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDto> getById(@PathVariable Long id) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        String role = SecurityUtil.getCurrentUserRole();

        if (currentUserId == null || role == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        return ResponseEntity.ok(service.getById(id, currentUserId, role));
    }

    @PreAuthorize("hasAuthority('VIEW_BOOKING')")
    @GetMapping
    public ResponseEntity<PagedResponse<BookingResponseDto>> list(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) CancellationPolicyName policyName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "bookingDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        String role = SecurityUtil.getCurrentUserRole();
        Long currentUserId = SecurityUtil.getCurrentUserId();

        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(service.list(null, status, hotelId, minPrice, maxPrice, policyName, pageable));
        }

        if ("HOTEL_MANAGER".equals(role)) {
            List<Long> hotelIds = hotelRepository.findByManagerId(currentUserId)
                    .stream().map(h -> h.getId()).toList();
            return ResponseEntity.ok(service.listByHotelIds(hotelIds, status, minPrice, maxPrice, policyName, pageable));
        }

        return ResponseEntity.ok(service.list(currentUserId, status, hotelId, minPrice, maxPrice, policyName, pageable));
    }

    @PreAuthorize("hasAuthority('UPDATE_BOOKING')")
    @PutMapping("/{id}")
    public ResponseEntity<BookingResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequestDto dto) {

        Long currentUserId = SecurityUtil.getCurrentUserId();
        String role = SecurityUtil.getCurrentUserRole();

        if (currentUserId == null || role == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        return ResponseEntity.ok(service.update(id, dto, currentUserId, role));
    }

    @PreAuthorize("hasAuthority('CONFIRM_BOOKING')")
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<BookingResponseDto> confirm(@PathVariable Long id) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        String role = SecurityUtil.getCurrentUserRole();

        if (currentUserId == null || role == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        return ResponseEntity.ok(service.confirm(id, currentUserId, role));
    }

    @PreAuthorize("hasAuthority('CONFIRM_BOOKING')")
    @PatchMapping("/{id}/complete")
    public ResponseEntity<BookingResponseDto> complete(@PathVariable Long id) {
        return ResponseEntity.ok(service.complete(id));
    }

    @PreAuthorize("hasAuthority('CANCEL_BOOKING')")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingResponseDto> cancel(@PathVariable Long id) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        String role = SecurityUtil.getCurrentUserRole();

        if (currentUserId == null || role == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        return ResponseEntity.ok(service.cancel(id, currentUserId, role));
    }

    @PreAuthorize("hasAuthority('DELETE_BOOKING')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number must be 0 or greater");
        }

        if (size < 1) {
            throw new IllegalArgumentException("Page size must be at least 1");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sortBy field: " + sortBy);
        }

        Sort.Direction direction;
        if ("asc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.DESC;
        } else {
            throw new IllegalArgumentException("Invalid sortDir value: " + sortDir);
        }

        Sort sort = Sort.by(direction, sortBy)
                .and(Sort.by(direction, "id"));

        return PageRequest.of(page, size, sort);
    }
}