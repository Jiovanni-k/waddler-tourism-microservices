package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {

    private final BookingService service;

    @PreAuthorize("hasAuthority('CREATE_BOOKING')")
    @PostMapping
    public BookingResponseDto create(@Valid @RequestBody BookingRequestDto dto) {
        return service.create(dto);
    }

    @PreAuthorize("hasAuthority('VIEW_BOOKING')")
    @GetMapping("/{id}")
    public BookingResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PreAuthorize("hasAuthority('VIEW_BOOKING')")
    @GetMapping
    public Page<BookingResponseDto> getAll(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) Long roomTypeId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long cancellationPolicyId,
            @RequestParam(required = false) CancellationPolicyName policyName,
            Pageable pageable
    ) {
        return service.getAll(userId, status, roomTypeId, minPrice, maxPrice,
                cancellationPolicyId, policyName, pageable);
    }

    @PreAuthorize("hasAuthority('CONFIRM_BOOKING')")
    @PatchMapping("/{id}/confirm")
    public BookingResponseDto confirm(@PathVariable Long id) {
        return service.confirm(id);
    }

    @PreAuthorize("hasAuthority('CANCEL_BOOKING')")
    @PatchMapping("/{id}/cancel")
    public BookingResponseDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PreAuthorize("hasAuthority('UPDATE_BOOKING')")
    @PutMapping("/{id}")
    public BookingResponseDto update(@PathVariable Long id, @Valid @RequestBody BookingRequestDto dto) {
        return service.update(id, dto);
    }

    @PreAuthorize("hasAuthority('DELETE_BOOKING')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}