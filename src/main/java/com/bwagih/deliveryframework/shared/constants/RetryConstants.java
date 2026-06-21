package com.bwagih.deliveryframework.shared.constants;

/**
 * RetryConstants
 *
 * Default retry configuration values.
 * These are the fallbacks when nothing is set in application.properties.
 * All values are overridable via DeliveryFrameworkProperties.
 */
public final class RetryConstants {

    private RetryConstants() {}

    public static final int    MAX_ATTEMPTS        = 5;
    public static final long   INITIAL_INTERVAL_MS = 1_000L;  // 1 second
    public static final double MULTIPLIER          = 2.0;
    public static final long   MAX_INTERVAL_MS     = 60_000L; // 1 minute
}
