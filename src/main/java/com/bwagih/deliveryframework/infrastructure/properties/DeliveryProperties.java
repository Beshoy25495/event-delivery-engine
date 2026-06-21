package com.bwagih.deliveryframework.infrastructure.properties;

import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "delivery")
public class DeliveryProperties {

    @Valid private RetryProps retry = new RetryProps();
    @Valid private SecurityProps security = new SecurityProps();

    @Data
    public static class RetryProps {
        @Min(1) private int maxAttempts = 5;
        @Min(100) private long initialIntervalMs = 1000L;
        private double multiplier = 2.0;
        @Min(1000) private long maxIntervalMs = 60000L;
        private long scannerIntervalMs = 30000L;
    }

    @Data
    public static class SecurityProps {
        private boolean enabled = true;
        @NotNull private SignatureAlgorithm algorithm = SignatureAlgorithm.HMAC_SHA256;
    }
}
