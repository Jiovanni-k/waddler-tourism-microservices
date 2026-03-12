package org.example.rest.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long>, JpaSpecificationExecutor<Inventory> {

    Optional<Inventory> findByRoomTypeIdAndDate(Long roomTypeId, LocalDate date);

    List<Inventory> findByRoomTypeId(Long roomTypeId);

    List<Inventory> findByRoomTypeIdAndDateBetween(Long roomTypeId, LocalDate dateFrom, LocalDate dateTo);

    boolean existsByRoomTypeIdAndDate(Long roomTypeId, LocalDate date);

    List<Inventory> findByRoomTypeIdAndAvailableRoomsGreaterThan(Long roomTypeId, int minAvailable);
}