package org.example.rest.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>,
        JpaSpecificationExecutor<Booking> {

    boolean existsByRoom_Id(Long roomId);
    boolean existsByRoom_IdAndStatusIn(Long roomId, List<BookingStatus> statuses);
    List<Booking> findByRoom_Id(Long roomId);
}