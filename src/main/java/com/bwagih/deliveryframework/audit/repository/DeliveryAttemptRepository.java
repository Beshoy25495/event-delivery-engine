package com.bwagih.deliveryframework.audit.repository;

import com.bwagih.deliveryframework.audit.model.DeliveryAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DeliveryAttemptRepository
 *
 * Append-only repository for the DELIVERY_ATTEMPT table.
 *
 * Rules:
 *  - Only save() and find*() are used here. No update, no delete.
 *  - Queries are ordered by attemptNumber so history reads chronologically.
 */
@Repository
public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttemptEntity, String> {

    /**
     * Returns all attempts for a given event, oldest first.
     * Used by AuditService to build the full delivery history.
     */
    List<DeliveryAttemptEntity> findByEventIdOrderByAttemptNumberAsc(String eventId);

    /**
     * Returns all attempts for a given endpoint, oldest first.
     * Useful for endpoint health diagnostics.
     */
    List<DeliveryAttemptEntity> findByEndpointIdOrderByCreatedAtAsc(String endpointId);

    /**
     * Counts total attempts for a given event.
     * Used by the retry module to decide whether max attempts is exceeded.
     */
    int countByEventId(String eventId);
}
