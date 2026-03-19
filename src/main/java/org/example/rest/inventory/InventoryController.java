package org.example.rest.inventory;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponseDto> create(
            @Valid @RequestBody InventoryRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getById(id));
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryResponseDto>> getByRoom(
            @PathVariable Long roomId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        if (dateFrom != null && dateTo != null) {
            return ResponseEntity.ok(inventoryService.getByRoomAndDateRange(roomId, dateFrom, dateTo));
        }
        return ResponseEntity.ok(inventoryService.getByRoom(roomId));
    }

    @GetMapping("/rooms/{roomId}/date/{date}")
    public ResponseEntity<InventoryResponseDto> getByRoomAndDate(
            @PathVariable Long roomId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(inventoryService.getByRoomAndDate(roomId, date));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequestDto dto
    ) {
        return ResponseEntity.ok(inventoryService.update(id, dto));
    }

    @PatchMapping("/rooms/{roomId}/date/{date}/reserve")
    public ResponseEntity<InventoryResponseDto> reserve(
            @PathVariable Long roomId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int count
    ) {
        return ResponseEntity.ok(inventoryService.reserve(roomId, date, count));
    }

    @PatchMapping("/rooms/{roomId}/date/{date}/release")
    public ResponseEntity<InventoryResponseDto> release(
            @PathVariable Long roomId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int count
    ) {
        return ResponseEntity.ok(inventoryService.release(roomId, date, count));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}