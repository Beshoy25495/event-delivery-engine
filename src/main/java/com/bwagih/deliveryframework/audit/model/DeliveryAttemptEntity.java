package com.bwagih.deliveryframework.audit.model;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * DeliveryAttemptEntity
 *
 * JPA entity for the DELIVERY_ATTEMPT table.
 * One row per delivery attempt – append-only, never updated or deleted.
 */
@Entity
@Table(name = TableConstants.DELIVERY_ATTEMPT)
@EntityListeners(AuditingEntityListener.class)
public class DeliveryAttemptEntity {

    @Id
    @Column(name = ColumnConstants.ID, nullable = false, updatable = false)
    private String id;

    @Column(name = ColumnConstants.EVENT_ID, nullable = false, updatable = false)
    private String eventId;

    @Column(name = ColumnConstants.ENDPOINT_ID, nullable = false, updatable = false)
    private String endpointId;

    @Column(name = ColumnConstants.ATTEMPT_NUMBER, nullable = false, updatable = false)
    private int attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.STATUS, nullable = false, updatable = false)
    private DeliveryStatus status;

    @Column(name = ColumnConstants.HTTP_STATUS, updatable = false)
    private Integer httpStatus;

    @Column(name = ColumnConstants.ERROR_MESSAGE, length = 2000, updatable = false)
    private String errorMessage;

    @Column(name = ColumnConstants.DURATION_MS, updatable = false)
    private Long durationMs;

    @CreatedDate
    @Column(name = ColumnConstants.CREATED_AT, nullable = false, updatable = false)
    private Instant createdAt;

    public DeliveryAttemptEntity() {}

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
