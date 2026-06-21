package com.bwagih.deliveryframework.quartz.job;

import java.time.Instant;

/**
 * DeliveryMetricsSnapshot
 *
 * Immutable point-in-time metrics reading produced by MetricsJob.
 *
 * Kept as a plain value object so it can be:
 *   - Logged as structured JSON
 *   - Pushed to a metrics system (Prometheus, Datadog, CloudWatch)
 *   - Exposed via a health/metrics REST endpoint
 *
 * All counts reflect the state of the database at the moment
 * MetricsJob ran. They are not real-time gauges.
 */
public class DeliveryMetricsSnapshot {

    private final Instant capturedAt;

    // ── DELIVERY_EVENT counts ─────────────────────────────────
    private final long pendingCount;
    private final long inProgressCount;
    private final long successCount;
    private final long failedCount;
    private final long deadCount;

    // ── DELIVERY_DLQ counts ───────────────────────────────────
    private final long dlqUnreplayedCount;
    private final long dlqReplayedCount;

    public DeliveryMetricsSnapshot(Instant capturedAt,
                                   long pendingCount,
                                   long inProgressCount,
                                   long successCount,
                                   long failedCount,
                                   long deadCount,
                                   long dlqUnreplayedCount,
                                   long dlqReplayedCount) {
        this.capturedAt        = capturedAt;
        this.pendingCount      = pendingCount;
        this.inProgressCount   = inProgressCount;
        this.successCount      = successCount;
        this.failedCount       = failedCount;
        this.deadCount         = deadCount;
        this.dlqUnreplayedCount = dlqUnreplayedCount;
        this.dlqReplayedCount  = dlqReplayedCount;
    }

    public Instant getCapturedAt()         { return capturedAt; }
    public long getPendingCount()          { return pendingCount; }
    public long getInProgressCount()       { return inProgressCount; }
    public long getSuccessCount()          { return successCount; }
    public long getFailedCount()           { return failedCount; }
    public long getDeadCount()             { return deadCount; }
    public long getDlqUnreplayedCount()    { return dlqUnreplayedCount; }
    public long getDlqReplayedCount()      { return dlqReplayedCount; }

    @Override
    public String toString() {
        return "DeliveryMetricsSnapshot{" +
                "capturedAt=" + capturedAt +
                ", pending=" + pendingCount +
                ", inProgress=" + inProgressCount +
                ", success=" + successCount +
                ", failed=" + failedCount +
                ", dead=" + deadCount +
                ", dlqUnreplayed=" + dlqUnreplayedCount +
                ", dlqReplayed=" + dlqReplayedCount +
                '}';
    }
}
