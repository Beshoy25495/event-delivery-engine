package com.bwagih.deliveryframework.starter;

import jakarta.validation.Valid;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * DeliveryFrameworkProperties
 *
 * Root configuration class for all delivery.* properties.
 * Validated at startup – misconfiguration fails fast with a clear error.
 *
 * Delegates to:
 *   RetryProperties    (delivery.retry.*)
 *   SecurityProperties (delivery.security.*)
 */
@Validated
@ConfigurationProperties(prefix = "delivery")
public class DeliveryFrameworkProperties {

    @Valid
    private RetryProperties retry = new RetryProperties();

    @Valid
    private SecurityProperties security = new SecurityProperties();

    public RetryProperties getRetry()              { return retry; }
    public void setRetry(RetryProperties v)        { this.retry = v; }

    public SecurityProperties getSecurity()        { return security; }
    public void setSecurity(SecurityProperties v)  { this.security = v; }
}
