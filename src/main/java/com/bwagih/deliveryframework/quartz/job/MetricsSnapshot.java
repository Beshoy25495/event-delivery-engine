package com.bwagih.deliveryframework.quartz.job;

import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
public class MetricsSnapshot implements Serializable {
    private Instant capturedAt;
    private long pending;
    private long inProgress;
    private long success;
    private long failed;
    private long dead;
    private long dlqUnreplayed;
    private long dlqReplayed;
}
