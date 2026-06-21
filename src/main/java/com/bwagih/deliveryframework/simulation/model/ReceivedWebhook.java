package com.bwagih.deliveryframework.simulation.model;

import lombok.Data;
import java.io.Serializable;

@Data
public class ReceivedWebhook implements Serializable {
    private String eventId;
    private String eventType;
    private String signature;
    private String attemptNumber;
    private String timestamp;
    private String payload;
    private String receivedAt;
}
