package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.IdempotencyRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.Optional;

@Repository
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecordEntity, String> {
    boolean existsByIdempotencyKey(String idempotencyKey);
    Optional<IdempotencyRecordEntity> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query("DELETE FROM IdempotencyRecordEntity i WHERE i.createdAt < :cutoff")
    int deleteExpiredRecords(@Param("cutoff") Instant cutoff);
}
