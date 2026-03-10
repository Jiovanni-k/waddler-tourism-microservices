package org.example.rest.eventreservation;
// i do not think i will use all the methods here, i will remove whatever i do not use later on.
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventReservationRepository extends JpaRepository<EventReservation, Long>,
        JpaSpecificationExecutor<EventReservation> {

    List<EventReservation> findByEvent_IdAndStatus(Long eventId, EventReservationStatus status);
    boolean existsByEvent_IdAndStatus(Long eventId, EventReservationStatus status);
    Optional<EventReservation> findByReservationCode(String reservationCode);
    List<EventReservation> findByDifficultyLevel(DifficultyLevel difficultyLevel);
    List<EventReservation> findByAgeRestriction(AgeRestriction ageRestriction);
    List<EventReservation> findByWeatherDependentTrue();
    List<EventReservation> findByInsuranceRequiredTrue();
    List<EventReservation> findByParticipantsCountGreaterThanEqual(Integer minParticipants);
    List<EventReservation> findByEventTypeIn(List<EventType> eventTypes);

    // counts total participants already reserved for an event (excluding cancelled)
    // used for capacity check before allowing a new reservation
    @Query("SELECT COALESCE(SUM(r.participantsCount), 0) FROM EventReservation r " +
            "WHERE r.event.id = :eventId AND r.status != 'CANCELLED'")
    Integer countTotalParticipantsByEventId(@Param("eventId") Long eventId);
}