package org.example.rest.inventory;

import java.time.LocalDate;
import java.util.List;

public interface InventoryService {

    InventoryResponseDto create(InventoryRequestDto dto);

    InventoryResponseDto getById(Long id);

    InventoryResponseDto getByRoomTypeAndDate(Long roomTypeId, LocalDate date);

    List<InventoryResponseDto> getByRoomType(Long roomTypeId);

    List<InventoryResponseDto> getByRoomTypeAndDateRange(Long roomTypeId, LocalDate dateFrom, LocalDate dateTo);

    InventoryResponseDto update(Long id, InventoryRequestDto dto);

    InventoryResponseDto reserve(Long roomTypeId, LocalDate date, int count);

    InventoryResponseDto release(Long roomTypeId, LocalDate date, int count);

    void delete(Long id);
}