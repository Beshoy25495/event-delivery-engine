package com.bwagih.deliveryframework.shared.dto.response;

import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
public class ReplayResult implements Serializable {
    private String eventId;
    private boolean accepted;
    private String reason;
    private Instant replayedAt;
}
