package com.bwagih.deliveryframework.starter;

import com.bwagih.deliveryframework.shared.constants.RetryConstants;
import jakarta.validation.constraints.Min;

/**
 * RetryProperties
 *
 * Retry configuration bound from delivery.retry.* in application.properties.
 *
 *   delivery.retry.max-attempts=5
 *   delivery.retry.initial-interval-ms=1000
 *   delivery.retry.multiplier=2.0
 *   delivery.retry.max-interval-ms=60000
 */
public class RetryProperties {

    /** Maximum delivery attempts before the event is moved to DLQ. */
    @Min(1)
    private int maxAttempts = RetryConstants.MAX_ATTEMPTS;

    /** First retry delay in milliseconds. */
    @Min(100)
    private long initialIntervalMs = RetryConstants.INITIAL_INTERVAL_MS;

    /** Backoff multiplier applied to each subsequent retry interval. */
    private double multiplier = RetryConstants.MULTIPLIER;

    /** Upper bound on retry interval in milliseconds. */
    @Min(1000)
    private long maxIntervalMs = RetryConstants.MAX_INTERVAL_MS;

    public int getMaxAttempts()              { return maxAttempts; }
    public void setMaxAttempts(int v)        { this.maxAttempts = v; }

    public long getInitialIntervalMs()       { return initialIntervalMs; }
    public void setInitialIntervalMs(long v) { this.initialIntervalMs = v; }

    public double getMultiplier()            { return multiplier; }
    public void setMultiplier(double v)      { this.multiplier = v; }

    public long getMaxIntervalMs()           { return maxIntervalMs; }
    public void setMaxIntervalMs(long v)     { this.maxIntervalMs = v; }
}
