package com.bwagih.deliveryframework.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DeliveryCircuitBreakerRegistry
 *
 * Creates and manages one Resilience4j CircuitBreaker per endpoint.
 *
 * Why per-endpoint circuit breakers?
 *   A shared circuit breaker would open for all endpoints if any one
 *   of them starts failing. Per-endpoint breakers isolate failures —
 *   a broken endpoint for customer A does not affect customer B.
 *
 * Circuit breaker states:
 *   CLOSED     → normal operation, all requests pass through
 *   OPEN       → endpoint is unhealthy, requests fail fast (no HTTP call made)
 *   HALF_OPEN  → test mode, limited requests pass through to probe recovery
 *
 * Configuration (all overridable via application.properties):
 *   delivery.resilience.failure-rate-threshold      (default: 50%)
 *   delivery.resilience.slow-call-rate-threshold    (default: 80%)
 *   delivery.resilience.slow-call-duration-ms       (default: 10000ms)
 *   delivery.resilience.sliding-window-size         (default: 10 calls)
 *   delivery.resilience.wait-duration-open-ms       (default: 30000ms)
 *   delivery.resilience.permitted-calls-half-open   (default: 3)
 */
@Component
public class DeliveryCircuitBreakerRegistry {

    private static final Logger log = LoggerFactory.getLogger(DeliveryCircuitBreakerRegistry.class);

    @Value("${delivery.resilience.failure-rate-threshold:50}")
    private float failureRateThreshold;

    @Value("${delivery.resilience.slow-call-rate-threshold:80}")
    private float slowCallRateThreshold;

    @Value("${delivery.resilience.slow-call-duration-ms:10000}")
    private long slowCallDurationMs;

    @Value("${delivery.resilience.sliding-window-size:10}")
    private int slidingWindowSize;

    @Value("${delivery.resilience.wait-duration-open-ms:30000}")
    private long waitDurationOpenMs;

    @Value("${delivery.resilience.permitted-calls-half-open:3}")
    private int permittedCallsHalfOpen;

    private final ConcurrentHashMap<String, CircuitBreaker> breakers = new ConcurrentHashMap<>();

    /**
     * Returns the CircuitBreaker for the given endpoint.
     * Creates one on first access and caches it for all subsequent calls.
     *
     * @param endpointId the endpoint to get a circuit breaker for
     */
    public CircuitBreaker getBreaker(String endpointId) {
        return breakers.computeIfAbsent(endpointId, this::createBreaker);
    }

    /**
     * Returns the current state of the circuit breaker for an endpoint.
     * Returns "UNKNOWN" if no breaker has been created yet for this endpoint.
     *
     * @param endpointId the endpoint to query
     */
    public String getBreakerState(String endpointId) {
        CircuitBreaker breaker = breakers.get(endpointId);
        return breaker == null ? "UNKNOWN" : breaker.getState().name();
    }

    /**
     * Resets the circuit breaker for an endpoint back to CLOSED state.
     * Used by operators after a known endpoint issue has been resolved.
     *
     * @param endpointId the endpoint to reset
     */
    public void reset(String endpointId) {
        CircuitBreaker breaker = breakers.get(endpointId);
        if (breaker != null) {
            breaker.reset();
            log.info("CircuitBreaker reset for endpoint={}", endpointId);
        }
    }

    // ── Private helpers ───────────────────────────────────────

    private CircuitBreaker createBreaker(String endpointId) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(failureRateThreshold)
                .slowCallRateThreshold(slowCallRateThreshold)
                .slowCallDurationThreshold(Duration.ofMillis(slowCallDurationMs))
                .slidingWindowSize(slidingWindowSize)
                .waitDurationInOpenState(Duration.ofMillis(waitDurationOpenMs))
                .permittedNumberOfCallsInHalfOpenState(permittedCallsHalfOpen)
                .build();

        CircuitBreaker breaker = CircuitBreaker.of(endpointId, config);

        breaker.getEventPublisher()
                .onStateTransition(event ->
                        log.warn("CircuitBreaker state change: endpoint={} {} → {}",
                                endpointId,
                                event.getStateTransition().getFromState(),
                                event.getStateTransition().getToState())
                );

        log.info("CircuitBreaker created for endpoint={}", endpointId);
        return breaker;
    }
}
