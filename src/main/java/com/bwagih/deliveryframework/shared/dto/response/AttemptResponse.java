package com.bwagih.deliveryframework.shared.dto.response;

import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
public class AttemptResponse implements Serializable {
    private String id;
    private String eventId;
    private String endpointId;
    private int attemptNumber;
    private DeliveryStatus status;
    private Integer httpStatus;
    private String errorMessage;
    private Long durationMs;
    private Instant createdAt;
}
