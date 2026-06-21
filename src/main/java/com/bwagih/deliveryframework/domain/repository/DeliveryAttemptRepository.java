package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.DeliveryAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttemptEntity, String> {
    List<DeliveryAttemptEntity> findByEvent_IdOrderByAttemptNumberAsc(String eventId);
    List<DeliveryAttemptEntity> findByEndpointIdOrderByCreatedAtAsc(String endpointId);
    int countByEvent_Id(String eventId);
}
