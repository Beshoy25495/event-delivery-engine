package com.bwagih.deliveryframework.shared.dto.request;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
public class RegisterEndpointRequest implements Serializable {
    @NotBlank private String customerId;
    @NotBlank private String name;
    @NotNull  private ChannelType channel;
    @NotBlank private String targetAddress;
    private String secret;
    private SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HMAC_SHA256;
}
