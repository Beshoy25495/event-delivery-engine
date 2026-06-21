package com.bwagih.deliveryframework.security.model;

import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;

/**
 * SignatureInput
 *
 * Value object carrying all the data needed to compute or verify an HMAC signature.
 *
 * The signed message is composed of:
 *   eventId + "." + eventType + "." + timestamp + "." + payload
 *
 * Using multiple fields prevents an attacker from swapping the payload of
 * one event into a request for a different event ID while reusing the signature.
 *
 * This object is built by SignatureGenerator before calling the JCA Mac.
 */
public class SignatureInput {

    private final String           eventId;
    private final String           eventType;
    private final String           timestamp;
    private final String           payload;
    private final String           secret;
    private final SignatureAlgorithm algorithm;

    public SignatureInput(String eventId,
                          String eventType,
                          String timestamp,
                          String payload,
                          String secret,
                          SignatureAlgorithm algorithm) {
        this.eventId   = eventId;
        this.eventType = eventType;
        this.timestamp = timestamp;
        this.payload   = payload;
        this.secret    = secret;
        this.algorithm = algorithm;
    }

    /**
     * Builds the canonical string that is fed to the HMAC function.
     * Format: {eventId}.{eventType}.{timestamp}.{payload}
     *
     * This format is stable — changing it would break all existing receivers.
     * Document it clearly in the integration guide.
     */
    public String toSignedMessage() {
        return eventId + "." + eventType + "." + timestamp + "." + payload;
    }

    public String getSecret()              { return secret; }
    public SignatureAlgorithm getAlgorithm(){ return algorithm; }
    public String getEventId()             { return eventId; }
    public String getEventType()           { return eventType; }
    public String getTimestamp()           { return timestamp; }
    public String getPayload()             { return payload; }
}
