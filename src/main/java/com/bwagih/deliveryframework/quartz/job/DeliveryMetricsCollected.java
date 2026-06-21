package com.bwagih.deliveryframework.quartz.job;

import org.springframework.context.ApplicationEvent;

/**
 * DeliveryMetricsCollected
 *
 * Spring ApplicationEvent published by MetricsJob after each metrics
 * collection cycle.
 *
 * Carries the full DeliveryMetricsSnapshot so any listener can consume
 * the metrics without being coupled to MetricsJob or to any specific
 * metrics backend.
 *
 * Example listeners the consuming application can register:
 *
 *   Micrometer (Prometheus / Datadog):
 *     @EventListener
 *     public void onMetrics(DeliveryMetricsCollected event) {
 *         Gauge.builder("delivery.pending", event.getSnapshot()::getPendingCount)
 *              .register(meterRegistry);
 *     }
 *
 *   CloudWatch:
 *     @EventListener
 *     public void onMetrics(DeliveryMetricsCollected event) {
 *         cloudWatchClient.putMetricData(...);
 *     }
 *
 * The framework itself does not couple to any metrics library —
 * that choice belongs to the consuming application.
 */
public class DeliveryMetricsCollected extends ApplicationEvent {

    private final DeliveryMetricsSnapshot snapshot;

    public DeliveryMetricsCollected(Object source, DeliveryMetricsSnapshot snapshot) {
        super(source);
        this.snapshot = snapshot;
    }

    /**
     * Returns the metrics snapshot collected at this point in time.
     */
    public DeliveryMetricsSnapshot getSnapshot() {
        return snapshot;
    }
}
