package org.example.rest.inventory;

public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(Long id) {
        super("Inventory not found with id: " + id);
    }

    public InventoryNotFoundException(Long roomTypeId, java.time.LocalDate date) {
        super("Inventory not found for roomTypeId: " + roomTypeId + " on date: " + date);
    }
}