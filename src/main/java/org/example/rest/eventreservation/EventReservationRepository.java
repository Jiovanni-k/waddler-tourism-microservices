package org.example.rest.eventreservation;
// i do not think i will use all the methods here, i will remove whatever i do not use later on.
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventReservationRepository extends JpaRepository<EventReservation, Long> {

    Optional<EventReservation> findByReservationCode(String reservationCode);

    List<EventReservation> findByHotelId(Long hotelId);

    List<EventReservation> findByHotelIdAndStartDateTimeBetween(Long hotelId, LocalDateTime start, LocalDateTime end);

    List<EventReservation> findByUserId(Long userId);

    List<EventReservation> findByUserIdAndStatus(Long userId, EventReservationStatus status);

    List<EventReservation> findByBookingId(Long bookingId);

    List<EventReservation> findByHotelIdAndEventType(Long hotelId, EventType eventType);

    List<EventReservation> findByHotelIdAndStatus(Long hotelId, EventReservationStatus status);

    List<EventReservation> findByDifficultyLevel(DifficultyLevel difficultyLevel);

    List<EventReservation> findByAgeRestriction(AgeRestriction ageRestriction);

    List<EventReservation> findByWeatherDependentTrue();

    List<EventReservation> findByInsuranceRequiredTrue();

    List<EventReservation> findByParticipantsCountGreaterThanEqual(Integer minParticipants);

    List<EventReservation> findByEventTypeIn(List<EventType> eventTypes);

    boolean existsByHotelIdAndStartDateTimeAndEventNameAndStatusNot(Long hotelId, LocalDateTime startDateTime, String eventName, EventReservationStatus status);
}