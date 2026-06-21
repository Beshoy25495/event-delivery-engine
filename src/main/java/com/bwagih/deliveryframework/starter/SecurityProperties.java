package com.bwagih.deliveryframework.starter;

import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import jakarta.validation.constraints.NotNull;

/**
 * SecurityProperties
 *
 * HMAC signing configuration bound from delivery.security.* in application.properties.
 *
 *   delivery.security.enabled=true
 *   delivery.security.algorithm=HMAC_SHA256
 */
public class SecurityProperties {

    /** Whether HMAC signing is enabled for all outgoing deliveries. */
    private boolean enabled = true;

    /** HMAC algorithm used for signing. */
    @NotNull
    private SignatureAlgorithm algorithm = SignatureAlgorithm.HMAC_SHA256;

    public boolean isEnabled()                     { return enabled; }
    public void setEnabled(boolean v)              { this.enabled = v; }

    public SignatureAlgorithm getAlgorithm()       { return algorithm; }
    public void setAlgorithm(SignatureAlgorithm v) { this.algorithm = v; }
}
