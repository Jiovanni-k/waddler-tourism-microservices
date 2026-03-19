package org.example.rest.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.rest.room.Room;
import org.example.rest.room.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public InventoryResponseDto create(InventoryRequestDto dto) {
        if (inventoryRepository.existsByRoomIdAndDate(dto.getRoomId(), dto.getDate())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for roomId: " + dto.getRoomId()
                            + " on date: " + dto.getDate());
        }

        if (dto.getAvailableRooms() > dto.getTotalRooms()) {
            throw new IllegalArgumentException("Available rooms cannot exceed total rooms");
        }

        Room room = findRoomOrThrow(dto.getRoomId());
        Inventory inventory = InventoryMapper.toEntity(dto, room);
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Created inventory id={} for roomId={} on date={}",
                saved.getId(), dto.getRoomId(), dto.getDate());
        return InventoryMapper.toDto(saved);
    }

    @Override
    public InventoryResponseDto getById(Long id) {
        return InventoryMapper.toDto(findOrThrow(id));
    }

    @Override
    public InventoryResponseDto getByRoomAndDate(Long roomId, LocalDate date) {
        Inventory inventory = inventoryRepository.findByRoomIdAndDate(roomId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomId, date));
        return InventoryMapper.toDto(inventory);
    }

    @Override
    public List<InventoryResponseDto> getByRoom(Long roomId) {
        return inventoryRepository.findByRoomId(roomId)
                .stream()
                .map(InventoryMapper::toDto)
                .toList();
    }

    @Override
    public List<InventoryResponseDto> getByRoomAndDateRange(Long roomId,
                                                                LocalDate dateFrom,
                                                                LocalDate dateTo) {
        if (dateFrom != null && dateTo != null && dateTo.isBefore(dateFrom)) {
            throw new IllegalArgumentException("dateTo must not be before dateFrom");
        }
        return inventoryRepository.findByRoomIdAndDateBetween(roomId, dateFrom, dateTo)
                .stream()
                .map(InventoryMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public InventoryResponseDto update(Long id, InventoryRequestDto dto) {
        Inventory inventory = findOrThrow(id);

        if (dto.getAvailableRooms() > dto.getTotalRooms()) {
            throw new IllegalArgumentException("Available rooms cannot exceed total rooms");
        }

        inventory.setTotalRooms(dto.getTotalRooms());
        inventory.setAvailableRooms(dto.getAvailableRooms());

        Inventory saved = inventoryRepository.save(inventory);
        log.info("Updated inventory id={}", id);
        return InventoryMapper.toDto(saved);
    }

    @Override
    @Transactional
    public InventoryResponseDto reserve(Long roomId, LocalDate date, int count) {
        Inventory inventory = inventoryRepository.findByRoomIdAndDate(roomId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomId, date));

        inventory.reserve(count);   // throws IllegalStateException if not enough rooms
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Reserved {} room(s) for roomId={} on date={}", count, roomId, date);
        return InventoryMapper.toDto(saved);
    }

    @Override
    @Transactional
    public InventoryResponseDto release(Long roomId, LocalDate date, int count) {
        Inventory inventory = inventoryRepository.findByRoomIdAndDate(roomId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomId, date));

        inventory.release(count);
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Released {} room(s) for roomId={} on date={}", count, roomId, date);
        return InventoryMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Inventory inventory = findOrThrow(id);
        inventoryRepository.delete(inventory);
        log.info("Deleted inventory id={}", id);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Inventory findOrThrow(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));
    }

    private Room findRoomOrThrow(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + roomId));
    }
}