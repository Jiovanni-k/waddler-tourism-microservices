package org.example.rest.hotel;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.amenity.AmenityDto;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService service;

    @GetMapping
    public ResponseEntity<Page<HotelResponseDto.SummaryResponse>> listHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer minStars,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "10")  int size,
            @RequestParam(defaultValue = "id")  String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(service.listHotels(city, minStars, minRating, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<HotelResponseDto.SummaryResponse>> searchHotels(
            @RequestParam String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.searchHotels(q, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HotelResponseDto.DetailResponse> getHotel(@PathVariable Long id) {
        return ResponseEntity.ok(service.getHotelById(id));
    }

    @GetMapping("/{id}/amenities")
    public ResponseEntity<List<AmenityDto>> getHotelAmenities(@PathVariable Long id) {
        return ResponseEntity.ok(service.getHotelAmenities(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('VIEW_HOTEL')")
    public ResponseEntity<List<HotelResponseDto.SummaryResponse>> myHotels() {
        Long managerId = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(managerId)) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.ok(service.getHotelsByManager(managerId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_HOTEL')")
    public ResponseEntity<HotelResponseDto.DetailResponse> createHotel(
            @Valid @RequestBody HotelRequestDto.CreateRequest dto
    ) {
        Long managerId = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(managerId)) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createHotel(dto, managerId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_HOTEL')")
    public ResponseEntity<HotelResponseDto.DetailResponse> updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody HotelRequestDto.UpdateRequest dto
    ) {
        Long managerId = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(managerId)) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.ok(service.updateHotel(id, dto, managerId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_HOTEL')")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        Long managerId = SecurityUtil.getCurrentUserId();
        if (Objects.isNull(managerId)) throw new IllegalArgumentException("Not authenticated");
        service.deleteHotel(id, managerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('APPROVE_HOTEL')")
    public ResponseEntity<List<HotelResponseDto.SummaryResponse>> pendingHotels() {
        return ResponseEntity.ok(service.getPendingHotels());
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('APPROVE_HOTEL')")
    public ResponseEntity<HotelResponseDto.DetailResponse> approveHotel(@PathVariable Long id) {
        return ResponseEntity.ok(service.approveHotel(id));
    }

    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasAuthority('APPROVE_HOTEL')")
    public ResponseEntity<HotelResponseDto.DetailResponse> reactivateHotel(@PathVariable Long id) {
        return ResponseEntity.ok(service.reactivateHotel(id));
    }

    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('SUSPEND_HOTEL')")
    public ResponseEntity<HotelResponseDto.DetailResponse> suspendHotel(@PathVariable Long id) {
        return ResponseEntity.ok(service.suspendHotel(id));
    }
}