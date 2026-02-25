package org.example.rest.tablereservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {

    Optional<TableReservation> findByReservationCode(String reservationCode);

    List<TableReservation> findByRestaurantId(Long restaurantId);

    List<TableReservation> findByRestaurantIdAndReservationDateTimeBetween(Long restaurantId, LocalDateTime start, LocalDateTime end);

    List<TableReservation> findByUserId(Long userId);

    List<TableReservation> findByUserIdAndStatus(Long userId, TableReservationStatus status);

    List<TableReservation> findByBookingId(Long bookingId);

    List<TableReservation> findByRestaurantIdAndStatus(Long restaurantId, TableReservationStatus status);

    boolean existsByRestaurantIdAndReservationDateTimeAndStatusNot(Long restaurantId, LocalDateTime reservationDateTime, TableReservationStatus status);

    List<TableReservation> findBySpecialOccasionIsNotNull();
}