package org.example.rest.cancellationpolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface CancellationPolicyRepository extends JpaRepository<CancellationPolicy, Long>,
        JpaSpecificationExecutor<CancellationPolicy> {

    Optional<CancellationPolicy> findByName(CancellationPolicyName name);

    List<CancellationPolicy> findByDescriptionContainingIgnoreCase(String keyword);
}