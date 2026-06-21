package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.DeadLetterEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeadLetterEventRepository extends JpaRepository<DeadLetterEventEntity, String> {
    Optional<DeadLetterEventEntity> findByOriginalEvent_Id(String originalEventId);
    List<DeadLetterEventEntity> findByReplayedAtIsNull();
    List<DeadLetterEventEntity> findByEndpointIdOrderByDeadAtDesc(String endpointId);
    long countByReplayedAtIsNull();
    long countByReplayedAtIsNotNull();

    @Modifying
    @Query("UPDATE DeadLetterEventEntity d SET d.replayedAt = :replayedAt WHERE d.originalEvent.id = :originalEventId AND d.replayedAt IS NULL")
    int markReplayed(@Param("originalEventId") String originalEventId, @Param("replayedAt") Instant replayedAt);
}
