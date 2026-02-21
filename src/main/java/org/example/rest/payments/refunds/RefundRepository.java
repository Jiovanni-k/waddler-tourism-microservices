package org.example.rest.payments.refunds;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long>,
        JpaSpecificationExecutor<Refund> {
}