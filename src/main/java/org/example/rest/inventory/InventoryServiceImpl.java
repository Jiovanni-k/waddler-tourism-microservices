package org.example.rest.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.rest.roomType.RoomType;
import org.example.rest.roomType.RoomTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final RoomTypeRepository roomTypeRepository;

    @Override
    @Transactional
    public InventoryResponseDto create(InventoryRequestDto dto) {
        if (inventoryRepository.existsByRoomTypeIdAndDate(dto.getRoomTypeId(), dto.getDate())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for roomTypeId: " + dto.getRoomTypeId()
                            + " on date: " + dto.getDate());
        }

        if (dto.getAvailableRooms() > dto.getTotalRooms()) {
            throw new IllegalArgumentException("Available rooms cannot exceed total rooms");
        }

        RoomType roomType = findRoomTypeOrThrow(dto.getRoomTypeId());
        Inventory inventory = InventoryMapper.toEntity(dto, roomType);
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Created inventory id={} for roomTypeId={} on date={}",
                saved.getId(), dto.getRoomTypeId(), dto.getDate());
        return InventoryMapper.toDto(saved);
    }

    @Override
    public InventoryResponseDto getById(Long id) {
        return InventoryMapper.toDto(findOrThrow(id));
    }

    @Override
    public InventoryResponseDto getByRoomTypeAndDate(Long roomTypeId, LocalDate date) {
        Inventory inventory = inventoryRepository.findByRoomTypeIdAndDate(roomTypeId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomTypeId, date));
        return InventoryMapper.toDto(inventory);
    }

    @Override
    public List<InventoryResponseDto> getByRoomType(Long roomTypeId) {
        return inventoryRepository.findByRoomTypeId(roomTypeId)
                .stream()
                .map(InventoryMapper::toDto)
                .toList();
    }

    @Override
    public List<InventoryResponseDto> getByRoomTypeAndDateRange(Long roomTypeId,
                                                                LocalDate dateFrom,
                                                                LocalDate dateTo) {
        if (dateFrom != null && dateTo != null && dateTo.isBefore(dateFrom)) {
            throw new IllegalArgumentException("dateTo must not be before dateFrom");
        }
        return inventoryRepository.findByRoomTypeIdAndDateBetween(roomTypeId, dateFrom, dateTo)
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
    public InventoryResponseDto reserve(Long roomTypeId, LocalDate date, int count) {
        Inventory inventory = inventoryRepository.findByRoomTypeIdAndDate(roomTypeId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomTypeId, date));

        inventory.reserve(count);   // throws IllegalStateException if not enough rooms
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Reserved {} room(s) for roomTypeId={} on date={}", count, roomTypeId, date);
        return InventoryMapper.toDto(saved);
    }

    @Override
    @Transactional
    public InventoryResponseDto release(Long roomTypeId, LocalDate date, int count) {
        Inventory inventory = inventoryRepository.findByRoomTypeIdAndDate(roomTypeId, date)
                .orElseThrow(() -> new InventoryNotFoundException(roomTypeId, date));

        inventory.release(count);
        Inventory saved = inventoryRepository.save(inventory);

        log.info("Released {} room(s) for roomTypeId={} on date={}", count, roomTypeId, date);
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

    private RoomType findRoomTypeOrThrow(Long roomTypeId) {
        return roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new IllegalArgumentException("RoomType not found with id: " + roomTypeId));
    }
}