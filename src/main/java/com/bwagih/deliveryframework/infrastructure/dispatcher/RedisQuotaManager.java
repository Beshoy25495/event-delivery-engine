package com.bwagih.deliveryframework.infrastructure.dispatcher;

import com.bwagih.deliveryframework.shared.constants.InfrastructureConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Slf4j
@Primary
@Component("redisQuotaManager")
@Profile("redis-quota")
@RequiredArgsConstructor
public class RedisQuotaManager extends QuotaManager {

    private final StringRedisTemplate redisTemplate;

    @Value("${delivery.dispatcher.max-concurrent-per-endpoint:5}")
    private int maxConcurrent;

    @Override
    public boolean isAllowed(String endpointId) {
        String key = InfrastructureConstants.REDIS_QUOTA_KEY_PREFIX + endpointId;
        Long current = redisTemplate.opsForValue().increment(key);
        if (current == null) return false;
        if (current == 1) redisTemplate.expire(key, Duration.ofSeconds(InfrastructureConstants.REDIS_QUOTA_TTL_SECONDS));
        if (current > maxConcurrent) { redisTemplate.opsForValue().decrement(key); return false; }
        return true;
    }

    @Override
    public void release(String endpointId) {
        String key = InfrastructureConstants.REDIS_QUOTA_KEY_PREFIX + endpointId;
        Long remaining = redisTemplate.opsForValue().decrement(key);
        if (remaining != null && remaining < 0) redisTemplate.opsForValue().set(key, "0");
    }

    @Override
    public int getInflightCount(String endpointId) {
        String value = redisTemplate.opsForValue().get(InfrastructureConstants.REDIS_QUOTA_KEY_PREFIX + endpointId);
        if (value == null) return 0;
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return 0; }
    }
}
