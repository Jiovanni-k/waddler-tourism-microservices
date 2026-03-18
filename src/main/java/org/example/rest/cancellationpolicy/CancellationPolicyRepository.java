package org.example.rest.cancellationpolicy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CancellationPolicyRepository extends JpaRepository<CancellationPolicy, Long>,
        JpaSpecificationExecutor<CancellationPolicy> {

    // get all policies for a specific hotel
    List<CancellationPolicy> findByHotel_Id(Long hotelId);

    // check if a specific policy belongs to a specific hotel
    boolean existsByIdAndHotel_Id(Long id, Long hotelId);

    // find a specific policy by name within a hotel — prevent duplicate names per hotel
    Optional<CancellationPolicy> findByHotel_IdAndName(Long hotelId, CancellationPolicyName name);
}