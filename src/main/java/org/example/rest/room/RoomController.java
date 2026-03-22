package org.example.rest.room;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
@Validated
public class RoomController {

    private final RoomService roomService;

    private static final Set<String> LIST_SORT_FIELDS = Set.of(
            "id", "name", "roomType", "basePrice", "maxCapacity",
            "totalRooms", "bedType", "active", "createdAt", "updatedAt"
    );

    // manager/admin creates a room under a hotel
    @PreAuthorize("hasAuthority('CREATE_ROOM')")
    @PostMapping
    public ResponseEntity<RoomResponseDto> create(
            @PathVariable Long hotelId,
            @Valid @RequestBody RoomRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.create(hotelId, dto));
    }

    // anyone authenticated can view a specific room
    @PreAuthorize("hasAuthority('VIEW_ROOM')")
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDto> getById(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(roomService.getById(hotelId, id));
    }

    // anyone authenticated can list rooms for a hotel with filters
    @PreAuthorize("hasAuthority('VIEW_ROOM')")
    @GetMapping
    public ResponseEntity<PagedResponse<RoomResponseDto>> list(
            @PathVariable Long hotelId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) RoomType roomType,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String bedType,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long cancellationPolicyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "basePrice") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(roomService.list(
                hotelId, name, roomType, active, bedType, minCapacity,
                minPrice, maxPrice, cancellationPolicyId, pageable));
    }

    // manager/admin updates a room
    @PreAuthorize("hasAuthority('UPDATE_ROOM')")
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDto> update(
            @PathVariable Long hotelId,
            @PathVariable Long id,
            @Valid @RequestBody RoomRequestDto dto) {
        return ResponseEntity.ok(roomService.update(hotelId, id, dto));
    }

    // manager/admin activates a room
    @PreAuthorize("hasAuthority('UPDATE_ROOM')")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<RoomResponseDto> activate(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(roomService.activate(hotelId, id));
    }

    // manager/admin deactivates a room (soft disable — maintenance, renovation, retirement)
    @PreAuthorize("hasAuthority('UPDATE_ROOM')")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<RoomResponseDto> deactivate(
            @PathVariable Long hotelId,
            @PathVariable Long id) {
        return ResponseEntity.ok(roomService.deactivate(hotelId, id));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        if (!LIST_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sortBy field: '" + sortBy + "'. Allowed fields: " + LIST_SORT_FIELDS);
        }
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}