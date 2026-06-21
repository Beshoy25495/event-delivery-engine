package com.bwagih.deliveryframework.infrastructure.kafka;

import lombok.Data;
import java.io.Serializable;

@Data
public class KafkaEventNotification implements Serializable {
    private String eventId;
    private String publishedAt;
}
