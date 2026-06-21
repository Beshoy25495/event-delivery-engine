package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryEventRepository extends JpaRepository<DeliveryEventEntity, String> {

    @Query("SELECT e FROM DeliveryEventEntity e WHERE e.status = :status ORDER BY e.createdAt ASC LIMIT :limit")
    List<DeliveryEventEntity> findPendingEvents(@Param("status") DeliveryStatus status, @Param("limit") int limit);

    @Query("""
        SELECT e FROM DeliveryEventEntity e
        WHERE e.status = :status AND e.retryStatus = :retryStatus AND e.nextRetryAt <= :now
        ORDER BY e.nextRetryAt ASC
        """)
    List<DeliveryEventEntity> findEventsReadyForRetry(
            @Param("status") DeliveryStatus status,
            @Param("retryStatus") RetryStatus retryStatus,
            @Param("now") Instant now);

    @Modifying
    @Query("""
        UPDATE DeliveryEventEntity e
        SET e.status = :inProgress, e.updatedAt = :now
        WHERE e.id = :eventId AND e.status = :pending
        """)
    int claimEvent(@Param("eventId") String eventId,
                   @Param("pending") DeliveryStatus pending,
                   @Param("inProgress") DeliveryStatus inProgress,
                   @Param("now") Instant now);

    boolean existsByIdempotencyKey(String idempotencyKey);
    Optional<DeliveryEventEntity> findByIdempotencyKey(String idempotencyKey);
    List<DeliveryEventEntity> findByStatus(DeliveryStatus status);
    long countByStatus(DeliveryStatus status);

    @Modifying
    @Query("""
        DELETE FROM DeliveryEventEntity e
        WHERE e.status IN (:successStatus, :deadStatus) AND e.updatedAt < :cutoff
        """)
    int deleteOldTerminalEvents(@Param("successStatus") DeliveryStatus successStatus,
                                @Param("deadStatus") DeliveryStatus deadStatus,
                                @Param("cutoff") Instant cutoff);

    @Query("""
        SELECT e FROM DeliveryEventEntity e
        WHERE e.endpoint.id = :endpointId
        AND e.sequenceNumber < :incomingSeq
        AND e.eventVersion >= :incomingVersion
        """)
    List<DeliveryEventEntity> findStaleOrOutOfOrder(
            @Param("endpointId") String endpointId,
            @Param("incomingSeq") Long incomingSeq,
            @Param("incomingVersion") Long incomingVersion);
}
