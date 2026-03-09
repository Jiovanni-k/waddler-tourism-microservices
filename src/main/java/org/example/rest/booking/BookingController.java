package org.example.rest.booking;


import lombok.RequiredArgsConstructor;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.springframework.data.domain.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {

    private final BookingService service;

    @PostMapping
    public BookingResponseDto create(@Valid @RequestBody BookingRequestDto dto) {
        return service.create(dto);
    }

    @GetMapping("/{id}")
    public BookingResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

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

    @PatchMapping("/{id}/confirm")
    public BookingResponseDto confirm(@PathVariable Long id) {
        return service.confirm(id);
    }

    @PatchMapping("/{id}/cancel")
    public BookingResponseDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PutMapping("/{id}")
    public BookingResponseDto update(@PathVariable Long id, @Valid @RequestBody BookingRequestDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}