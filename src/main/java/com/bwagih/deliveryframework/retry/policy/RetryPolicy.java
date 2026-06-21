package com.bwagih.deliveryframework.retry.policy;

import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import java.time.Instant;

public interface RetryPolicy {
    boolean shouldRetry(DeliveryEventEntity entity);
    Instant nextRetryTime(DeliveryEventEntity entity, Instant now);
}
