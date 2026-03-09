package org.example.rest.eventreservation;
// i do not think i will use all the methods here, i will remove whatever i do not use later on.
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventReservationRepository extends JpaRepository<EventReservation, Long> {
    List<EventReservation> findByEvent_IdAndStatus(Long eventId, EventReservationStatus status);
    boolean existsByEvent_IdAndStatus(Long eventId, EventReservationStatus status);
    Optional<EventReservation> findByReservationCode(String reservationCode);
    List<EventReservation> findByDifficultyLevel(DifficultyLevel difficultyLevel);
    List<EventReservation> findByAgeRestriction(AgeRestriction ageRestriction);
    List<EventReservation> findByWeatherDependentTrue();
    List<EventReservation> findByInsuranceRequiredTrue();
    List<EventReservation> findByParticipantsCountGreaterThanEqual(Integer minParticipants);
    List<EventReservation> findByEventTypeIn(List<EventType> eventTypes);


}