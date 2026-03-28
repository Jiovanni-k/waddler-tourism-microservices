package org.example.rest.inventory;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.room.RoomNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.example.rest.room.Room;
import org.example.rest.room.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Objects;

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
        if (Objects.nonNull(dateFrom) && Objects.nonNull(dateTo) && dateTo.isBefore(dateFrom)) {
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

    private Inventory findOrThrow(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));
    }

    private Room findRoomOrThrow(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));
    }

    @Override
    public PagedResponse<InventoryResponseDto> list(Long roomId,
                                                    java.time.LocalDate dateFrom,
                                                    java.time.LocalDate dateTo,
                                                    Pageable pageable) {
        java.util.List<InventoryResponseDto> all;
        if (dateFrom != null && dateTo != null) {
            all = inventoryRepository.findByRoomIdAndDateBetween(roomId, dateFrom, dateTo)
                    .stream().map(InventoryMapper::toDto).toList();
        } else {
            all = inventoryRepository.findByRoomId(roomId)
                    .stream().map(InventoryMapper::toDto).toList();
        }
        int start = (int) pageable.getOffset();
        int end   = Math.min(start + pageable.getPageSize(), all.size());
        java.util.List<InventoryResponseDto> pageContent = start >= all.size()
                ? java.util.List.of() : all.subList(start, end);
        return new PagedResponse<>(
                pageContent,
                pageable.getPageNumber(),
                pageable.getPageSize(),
                all.size(),
                (int) Math.ceil((double) all.size() / pageable.getPageSize()),
                end >= all.size()
        );
    }
}