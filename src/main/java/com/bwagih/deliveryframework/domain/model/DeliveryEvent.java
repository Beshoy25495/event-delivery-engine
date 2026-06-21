package com.bwagih.deliveryframework.domain.model;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;

import java.time.Instant;
import java.util.Map;

/**
 * DeliveryEvent
 *
 * Core domain model representing a single event that must be delivered
 * to a customer endpoint.
 *
 * Lifecycle:
 *   1. Created by OutboxService when business layer calls publish().
 *   2. Picked up by Dispatcher and assigned to a DeliveryWorker.
 *   3. Worker attempts delivery and updates status.
 *   4. On failure, RetryService schedules the next attempt.
 *   5. After all retries are exhausted, DeadLetterService moves it to DLQ.
 *   6. Operator can trigger replay via ReplayService.
 *
 * This is a plain Java object — no JPA, no Spring annotations.
 * Persistence is handled by DeliveryEventEntity in the entity package.
 */
public class DeliveryEvent {

    private String             id;
    private String             endpointId;
    private String             eventType;
    private String             payload;
    private ChannelType        channel;
    private DeliveryStatus     status;
    private RetryStatus        retryStatus;
    private String             idempotencyKey;
    private int                attemptCount;
    private Instant            nextRetryAt;
    private Map<String, String> metadata;
    private Instant            createdAt;
    private Instant            updatedAt;

    public DeliveryEvent() {}

    public String getId()                       { return id; }
    public void setId(String v)                 { this.id = v; }

    public String getEndpointId()               { return endpointId; }
    public void setEndpointId(String v)         { this.endpointId = v; }

    public String getEventType()                { return eventType; }
    public void setEventType(String v)          { this.eventType = v; }

    public String getPayload()                  { return payload; }
    public void setPayload(String v)            { this.payload = v; }

    public ChannelType getChannel()             { return channel; }
    public void setChannel(ChannelType v)       { this.channel = v; }

    public DeliveryStatus getStatus()           { return status; }
    public void setStatus(DeliveryStatus v)     { this.status = v; }

    public RetryStatus getRetryStatus()         { return retryStatus; }
    public void setRetryStatus(RetryStatus v)   { this.retryStatus = v; }

    public String getIdempotencyKey()           { return idempotencyKey; }
    public void setIdempotencyKey(String v)     { this.idempotencyKey = v; }

    public int getAttemptCount()                { return attemptCount; }
    public void setAttemptCount(int v)          { this.attemptCount = v; }

    public Instant getNextRetryAt()             { return nextRetryAt; }
    public void setNextRetryAt(Instant v)       { this.nextRetryAt = v; }

    public Map<String, String> getMetadata()    { return metadata; }
    public void setMetadata(Map<String, String> v) { this.metadata = v; }

    public Instant getCreatedAt()               { return createdAt; }
    public void setCreatedAt(Instant v)         { this.createdAt = v; }

    public Instant getUpdatedAt()               { return updatedAt; }
    public void setUpdatedAt(Instant v)         { this.updatedAt = v; }
}
