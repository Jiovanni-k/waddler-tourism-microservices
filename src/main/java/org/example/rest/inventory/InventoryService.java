package org.example.rest.inventory;

import java.time.LocalDate;
import java.util.List;

public interface InventoryService {

    InventoryResponseDto create(InventoryRequestDto dto);

    InventoryResponseDto getById(Long id);

    InventoryResponseDto getByRoomAndDate(Long roomId, LocalDate date);

    List<InventoryResponseDto> getByRoom(Long roomId);

    List<InventoryResponseDto> getByRoomAndDateRange(Long roomId, LocalDate dateFrom, LocalDate dateTo);

    InventoryResponseDto update(Long id, InventoryRequestDto dto);

    InventoryResponseDto reserve(Long roomId, LocalDate date, int count);

    InventoryResponseDto release(Long roomId, LocalDate date, int count);

    void delete(Long id);
}