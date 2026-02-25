package org.example.rest.cancellationpolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CancellationPolicyRepository extends JpaRepository<CancellationPolicy, Long> {

    List<CancellationPolicy> findByHotelId(Long hotelId);

    List<CancellationPolicy> findByHotelIdOrderByDaysBeforeCheckinDesc(Long hotelId);

    Optional<CancellationPolicy> findByHotelIdAndIsDefaultTrue(Long hotelId);

    List<CancellationPolicy> findByIsDefaultTrue();

    boolean existsByHotelIdAndName(Long hotelId, CancellationPolicyName name);
}