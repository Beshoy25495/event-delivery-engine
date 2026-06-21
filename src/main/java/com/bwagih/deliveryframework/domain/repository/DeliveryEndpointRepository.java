package com.bwagih.deliveryframework.domain.repository;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryEndpointRepository extends JpaRepository<DeliveryEndpointEntity, String> {
    Optional<DeliveryEndpointEntity> findByIdAndEnabledTrue(String id);
    List<DeliveryEndpointEntity> findByCustomerId(String customerId);
    List<DeliveryEndpointEntity> findByEnabledTrue();
}
