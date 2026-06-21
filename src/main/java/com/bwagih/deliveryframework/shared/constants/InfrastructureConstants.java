package com.bwagih.deliveryframework.shared.constants;
public final class InfrastructureConstants {
    private InfrastructureConstants() {}
    public static final String REDIS_QUOTA_KEY_PREFIX  = "delivery:quota:";
    public static final long   REDIS_QUOTA_TTL_SECONDS = 60L;
    public static final String KAFKA_DELIVERY_EVENTS_TOPIC = "delivery-events";
}
