package com.bwagih.deliveryframework.shared.dto.response;

import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
public class DeliveryResponse implements Serializable {
    private String eventId;
    private String idempotencyKey;
    private DeliveryStatus status;
    private Instant acceptedAt;
    private String message;
}
