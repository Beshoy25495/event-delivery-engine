package com.bwagih.deliveryframework.shared.dto.request;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.Map;

@Data
public class PublishEventRequest implements Serializable {
    @NotBlank private String endpointId;
    @NotBlank private String eventType;
    @NotBlank private String payload;
    @NotNull  private ChannelType channel;
    private String idempotencyKey;
    private Map<String, String> metadata;
}
