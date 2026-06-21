package com.bwagih.deliveryframework.retry.policy;

import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.infrastructure.properties.DeliveryProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class ExponentialBackoffPolicy implements RetryPolicy {

    private final DeliveryProperties properties;

    @Override
    public boolean shouldRetry(DeliveryEventEntity entity) {
        return entity.getAttemptCount() < properties.getRetry().getMaxAttempts();
    }

    @Override
    public Instant nextRetryTime(DeliveryEventEntity entity, Instant now) {
        long   initial    = properties.getRetry().getInitialIntervalMs();
        double multiplier = properties.getRetry().getMultiplier();
        long   max        = properties.getRetry().getMaxIntervalMs();
        long   delay      = Math.min((long)(initial * Math.pow(multiplier, entity.getAttemptCount())), max);
        return now.plusMillis(delay);
    }
}
