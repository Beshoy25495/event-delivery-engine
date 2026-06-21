package com.bwagih.deliveryframework.domain.model;

import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;

import java.time.Instant;

/**
 * DeliveryEndpoint
 *
 * Represents a registered destination that can receive events.
 * Each endpoint belongs to one customer and targets one delivery channel.
 *
 * For webhook endpoints, the URL and secret are required.
 * The secret is used by SignatureGenerator to produce the HMAC header.
 *
 * An endpoint can be enabled or disabled by an operator without
 * deleting it. Disabled endpoints are skipped by the Dispatcher.
 */
public class DeliveryEndpoint {

    private String             id;
    private String             customerId;
    private String             name;
    private ChannelType        channel;

    /** HTTP URL for WEBHOOK channel. Channel-specific for EMAIL, SMS, PUSH. */
    private String             targetAddress;

    /** HMAC signing secret. Stored encrypted at rest. */
    private String             secret;

    private SignatureAlgorithm signatureAlgorithm;
    private boolean            enabled;
    private Instant            createdAt;
    private Instant            updatedAt;

    public DeliveryEndpoint() {}

    public String getId()                              { return id; }
    public void setId(String v)                        { this.id = v; }

    public String getCustomerId()                      { return customerId; }
    public void setCustomerId(String v)                { this.customerId = v; }

    public String getName()                            { return name; }
    public void setName(String v)                      { this.name = v; }

    public ChannelType getChannel()                    { return channel; }
    public void setChannel(ChannelType v)              { this.channel = v; }

    public String getTargetAddress()                   { return targetAddress; }
    public void setTargetAddress(String v)             { this.targetAddress = v; }

    public String getSecret()                          { return secret; }
    public void setSecret(String v)                    { this.secret = v; }

    public SignatureAlgorithm getSignatureAlgorithm()  { return signatureAlgorithm; }
    public void setSignatureAlgorithm(SignatureAlgorithm v) { this.signatureAlgorithm = v; }

    public boolean isEnabled()                         { return enabled; }
    public void setEnabled(boolean v)                  { this.enabled = v; }

    public Instant getCreatedAt()                      { return createdAt; }
    public void setCreatedAt(Instant v)                { this.createdAt = v; }

    public Instant getUpdatedAt()                      { return updatedAt; }
    public void setUpdatedAt(Instant v)                { this.updatedAt = v; }
}
