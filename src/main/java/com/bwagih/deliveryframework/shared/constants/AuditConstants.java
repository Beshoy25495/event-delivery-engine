package com.bwagih.deliveryframework.shared.constants;

/**
 * AuditConstants
 *
 * Action label constants written to the audit trail.
 * Used by AuditService when recording delivery lifecycle events.
 */
public final class AuditConstants {

    private AuditConstants() {}

    public static final String EVENT_PUBLISHED  = "EVENT_PUBLISHED";
    public static final String DELIVERY_SUCCESS = "DELIVERY_SUCCESS";
    public static final String DELIVERY_FAILED  = "DELIVERY_FAILED";
    public static final String RETRY_SCHEDULED  = "RETRY_SCHEDULED";
    public static final String MOVED_TO_DLQ     = "MOVED_TO_DLQ";
    public static final String REPLAYED         = "REPLAYED";
}
