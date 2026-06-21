package com.bwagih.deliveryframework.audit.model;

import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;

import java.time.Instant;

/**
 * DeliveryAttemptRecord
 *
 * Read-only representation of a single delivery attempt returned
 * from AuditService to callers (controllers, admin tools).
 *
 * Keeps the JPA entity internal to the audit package.
 * Callers never touch DeliveryAttemptEntity directly.
 */
public class DeliveryAttemptRecord {

    private String         id;
    private String         eventId;
    private String         endpointId;
    private int            attemptNumber;
    private DeliveryStatus status;
    private Integer        httpStatus;
    private String         errorMessage;
    private Long           durationMs;
    private Instant        createdAt;

    public DeliveryAttemptRecord() {}

    public String getId()                  { return id; }
    public void setId(String v)            { this.id = v; }

    public String getEventId()             { return eventId; }
    public void setEventId(String v)       { this.eventId = v; }

    public String getEndpointId()          { return endpointId; }
    public void setEndpointId(String v)    { this.endpointId = v; }

    public int getAttemptNumber()          { return attemptNumber; }
    public void setAttemptNumber(int v)    { this.attemptNumber = v; }

    public DeliveryStatus getStatus()      { return status; }
    public void setStatus(DeliveryStatus v){ this.status = v; }

    public Integer getHttpStatus()         { return httpStatus; }
    public void setHttpStatus(Integer v)   { this.httpStatus = v; }

    public String getErrorMessage()        { return errorMessage; }
    public void setErrorMessage(String v)  { this.errorMessage = v; }

    public Long getDurationMs()            { return durationMs; }
    public void setDurationMs(Long v)      { this.durationMs = v; }

    public Instant getCreatedAt()          { return createdAt; }
    public void setCreatedAt(Instant v)    { this.createdAt = v; }
}
