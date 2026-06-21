package com.bwagih.deliveryframework.shared.dto.response;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
public class EventResponse implements Serializable {
    private String id;
    private String endpointId;
    private String eventType;
    private DeliveryStatus status;
    private RetryStatus retryStatus;
    private ChannelType channel;
    private String idempotencyKey;
    private int attemptCount;
    private Integer failedAttemptCount;
    private Long sequenceNumber;
    private Long eventVersion;
    private Instant nextRetryAt;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
