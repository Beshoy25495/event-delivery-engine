package com.bwagih.deliveryframework.domain.model;

import java.time.Instant;

/**
 * ReplayTask
 *
 * Represents a single event that has been queued for replay
 * following an operator request via the replay API.
 *
 * When an operator calls POST /api/v1/delivery/replay with a list
 * of event IDs, the ReplayService creates one ReplayTask per event
 * and moves each original event back to PENDING status.
 *
 * The ReplayScannerJob (Quartz) picks up these tasks and re-submits
 * them to the outbox for delivery.
 *
 * The reason field is stored for the audit trail so there is a clear
 * record of why the replay was triggered.
 */
public class ReplayTask {

    private String  id;

    /** The event being replayed. */
    private String  eventId;

    /** Operator-supplied reason for the replay (recorded in audit). */
    private String  reason;

    /** When the replay was requested. */
    private Instant requestedAt;

    /** When the replay was actually executed, null if still pending. */
    private Instant executedAt;

    public ReplayTask() {}

    public String getId()                  { return id; }
    public void setId(String v)            { this.id = v; }

    public String getEventId()             { return eventId; }
    public void setEventId(String v)       { this.eventId = v; }

    public String getReason()              { return reason; }
    public void setReason(String v)        { this.reason = v; }

    public Instant getRequestedAt()        { return requestedAt; }
    public void setRequestedAt(Instant v)  { this.requestedAt = v; }

    public Instant getExecutedAt()         { return executedAt; }
    public void setExecutedAt(Instant v)   { this.executedAt = v; }
}
