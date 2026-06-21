package com.bwagih.deliveryframework.shared.dto.response;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
public class EndpointResponse implements Serializable {
    private String id;
    private String customerId;
    private String name;
    private ChannelType channel;
    private String targetAddress;
    private SignatureAlgorithm signatureAlgorithm;
    private boolean enabled;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
