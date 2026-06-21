package com.bwagih.deliveryframework.infrastructure.dispatcher;

import com.bwagih.deliveryframework.shared.constants.InfrastructureConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@ConditionalOnMissingBean(name = "redisQuotaManager")
public class QuotaManager {

    @Value("${delivery.dispatcher.max-concurrent-per-endpoint:5}")
    private int maxConcurrent;

    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    public boolean isAllowed(String endpointId) {
        AtomicInteger counter = counters.computeIfAbsent(endpointId, k -> new AtomicInteger(0));
        while (true) {
            int current = counter.get();
            if (current >= maxConcurrent) return false;
            if (counter.compareAndSet(current, current + 1)) return true;
        }
    }

    public void release(String endpointId) {
        AtomicInteger counter = counters.get(endpointId);
        if (counter != null && counter.get() > 0) counter.decrementAndGet();
    }

    public int getInflightCount(String endpointId) {
        AtomicInteger c = counters.get(endpointId);
        return c == null ? 0 : c.get();
    }
}
