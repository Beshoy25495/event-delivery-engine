package com.bwagih.deliveryframework.domain.model;

import com.bwagih.deliveryframework.shared.enums.ChannelType;

import java.time.Instant;

/**
 * DeadLetterEvent
 *
 * Represents an event that has exhausted all delivery retry attempts
 * and has been moved to the Dead Letter Queue (DLQ).
 *
 * A dead letter event is a snapshot of the original DeliveryEvent
 * at the time it was moved to the DLQ. It carries the original payload
 * and the reason for final failure so operators can investigate and replay.
 *
 * Replay moves the event back to PENDING status in DELIVERY_EVENT
 * and creates a new DeliveryEvent. The dead letter record itself
 * is never deleted — it stays as a permanent audit record.
 */
public class DeadLetterEvent {

    private String      id;

    /** Reference to the original event in DELIVERY_EVENT. */
    private String      originalEventId;

    private String      endpointId;
    private String      eventType;
    private String      payload;
    private ChannelType channel;

    /** Total attempts that were made before giving up. */
    private int         totalAttempts;

    /** Error message from the final failed attempt. */
    private String      lastErrorMessage;

    /** HTTP status from the final failed attempt, null for non-HTTP channels. */
    private Integer     lastHttpStatus;

    /** When the event was moved to the DLQ. */
    private Instant     deadAt;

    /** When the event was replayed, null if not yet replayed. */
    private Instant     replayedAt;

    public DeadLetterEvent() {}

    public String getId()                      { return id; }
    public void setId(String v)                { this.id = v; }

    public String getOriginalEventId()         { return originalEventId; }
    public void setOriginalEventId(String v)   { this.originalEventId = v; }

    public String getEndpointId()              { return endpointId; }
    public void setEndpointId(String v)        { this.endpointId = v; }

    public String getEventType()               { return eventType; }
    public void setEventType(String v)         { this.eventType = v; }

    public String getPayload()                 { return payload; }
    public void setPayload(String v)           { this.payload = v; }

    public ChannelType getChannel()            { return channel; }
    public void setChannel(ChannelType v)      { this.channel = v; }

    public int getTotalAttempts()              { return totalAttempts; }
    public void setTotalAttempts(int v)        { this.totalAttempts = v; }

    public String getLastErrorMessage()        { return lastErrorMessage; }
    public void setLastErrorMessage(String v)  { this.lastErrorMessage = v; }

    public Integer getLastHttpStatus()         { return lastHttpStatus; }
    public void setLastHttpStatus(Integer v)   { this.lastHttpStatus = v; }

    public Instant getDeadAt()                 { return deadAt; }
    public void setDeadAt(Instant v)           { this.deadAt = v; }

    public Instant getReplayedAt()             { return replayedAt; }
    public void setReplayedAt(Instant v)       { this.replayedAt = v; }
}
