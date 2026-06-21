package com.bwagih.deliveryframework.domain.model;

import java.time.Instant;

/**
 * IdempotencyRecord
 *
 * Stores an idempotency key that has been consumed by a publish() call.
 *
 * When a caller publishes an event with an idempotency key, the framework:
 *   1. Checks DELIVERY_IDEMPOTENCY for an existing record with that key.
 *   2. If found → throws DuplicateEventException with the original event ID.
 *   3. If not found → inserts a new record and proceeds with delivery.
 *
 * This prevents duplicate events from being created even if the caller
 * retries a publish() call after a timeout or network failure.
 *
 * Financial safety note:
 *   Records are never deleted during normal operation.
 *   Retention cleanup is handled by the Quartz CleanupJob after a
 *   configurable TTL (default: 30 days).
 */
public class IdempotencyRecord {

    private String  id;

    /** The caller-supplied or auto-generated idempotency key. */
    private String  idempotencyKey;

    /** The event ID that was created for this key. */
    private String  eventId;

    /** When this record was created. */
    private Instant createdAt;

    public IdempotencyRecord() {}

    public String getId()                  { return id; }
    public void setId(String v)            { this.id = v; }

    public String getIdempotencyKey()      { return idempotencyKey; }
    public void setIdempotencyKey(String v){ this.idempotencyKey = v; }

    public String getEventId()             { return eventId; }
    public void setEventId(String v)       { this.eventId = v; }

    public Instant getCreatedAt()          { return createdAt; }
    public void setCreatedAt(Instant v)    { this.createdAt = v; }
}
