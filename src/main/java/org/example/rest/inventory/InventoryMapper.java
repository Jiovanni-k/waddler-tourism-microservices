package org.example.rest.inventory;

import org.example.rest.roomType.RoomType;

public final class InventoryMapper {

    private InventoryMapper() {}

    public static Inventory toEntity(InventoryRequestDto dto, RoomType roomType) {
        if (dto == null) return null;
        return Inventory.builder()
                .roomType(roomType)
                .date(dto.getDate())
                .totalRooms(dto.getTotalRooms())
                .availableRooms(dto.getAvailableRooms())
                .build();
    }

    public static InventoryResponseDto toDto(Inventory inventory) {
        if (inventory == null) return null;

        String roomTypeName = inventory.getRoomType() != null
                ? inventory.getRoomType().getName()
                : null;

        Long roomTypeId = inventory.getRoomType() != null
                ? inventory.getRoomType().getId()
                : null;

        int booked = inventory.getTotalRooms() - inventory.getAvailableRooms();

        return InventoryResponseDto.builder()
                .id(inventory.getId())
                .roomTypeId(roomTypeId)
                .roomTypeName(roomTypeName)
                .date(inventory.getDate())
                .totalRooms(inventory.getTotalRooms())
                .availableRooms(inventory.getAvailableRooms())
                .bookedRooms(booked)
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}