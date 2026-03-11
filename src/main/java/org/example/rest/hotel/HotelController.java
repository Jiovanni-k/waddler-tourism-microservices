package org.example.rest.hotel;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/hotels")
public class HotelController {

    private final HotelService service;

    public HotelController(HotelService service) {
        this.service = service;
    }

    // ── LIST / SEARCH ─────────────────────────────────────────────────────────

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
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "10")  int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.searchHotels(q, pageable));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<HotelResponseDto.SummaryResponse>> nearbyHotels(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm
    ) {
        return ResponseEntity.ok(service.findNearbyHotels(lat, lng, radiusKm));
    }

    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<HotelResponseDto.SummaryResponse>> hotelsByManager(
            @PathVariable Long managerId
    ) {
        return ResponseEntity.ok(service.getHotelsByManager(managerId));
    }

    // ── SINGLE HOTEL ─────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<HotelResponseDto.DetailResponse> getHotel(@PathVariable Long id) {
        return ResponseEntity.ok(service.getHotelById(id));
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * @param managerId  The ID of the authenticated manager.
     *                   In a real app this would come from the security context,
     *                   not a query param — but we keep it simple for now.
     */
    @PostMapping
    public ResponseEntity<HotelResponseDto.DetailResponse> createHotel(
            @RequestParam Long managerId,
            @Valid @RequestBody HotelRequestDto.CreateRequest dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createHotel(dto, managerId));
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<HotelResponseDto.DetailResponse> updateHotel(
            @PathVariable Long id,
            @RequestParam Long managerId,
            @Valid @RequestBody HotelRequestDto.UpdateRequest dto
    ) {
        return ResponseEntity.ok(service.updateHotel(id, dto, managerId));
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(
            @PathVariable Long id,
            @RequestParam Long managerId
    ) {
        service.deleteHotel(id, managerId);
        return ResponseEntity.noContent().build();
    }
}