package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.ReplayTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReplayTaskRepository extends JpaRepository<ReplayTaskEntity, String> {
    List<ReplayTaskEntity> findByExecutedAtIsNullOrderByRequestedAtAsc();
    List<ReplayTaskEntity> findByEventIdOrderByRequestedAtDesc(String eventId);
}
