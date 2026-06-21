package com.bwagih.deliveryframework.infrastructure.kafka;

import com.bwagih.deliveryframework.shared.constants.InfrastructureConstants;
import com.bwagih.deliveryframework.shared.utility.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Slf4j
@Component
@Profile("kafka-events")
@RequiredArgsConstructor
public class DeliveryEventKafkaPublisher {

    private final KafkaTemplate<String, String> deliveryKafkaTemplate;

    public void publish(String eventId) {
        try {
            KafkaEventNotification n = new KafkaEventNotification();
            n.setEventId(eventId);
            n.setPublishedAt(Instant.now().toString());
            deliveryKafkaTemplate.send(InfrastructureConstants.KAFKA_DELIVERY_EVENTS_TOPIC,
                    eventId, JsonUtils.toJson(n));
        } catch (Exception ex) {
            log.error("Kafka publish failed for eventId={}", eventId, ex);
        }
    }
}
