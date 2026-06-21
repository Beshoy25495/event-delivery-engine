package com.bwagih.deliveryframework.infrastructure.kafka;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Profile("kafka-events")
public class KafkaConfig {

    @Value("${delivery.kafka.bootstrap-servers:localhost:9092}") private String bootstrapServers;
    @Value("${delivery.kafka.acks:1}")                           private String acks;
    @Value("${delivery.kafka.retries:3}")                        private int retries;

    @Bean
    public ProducerFactory<String, String> deliveryKafkaProducerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,         bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,      StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,    StringSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG,                      acks);
        props.put(ProducerConfig.RETRIES_CONFIG,                   retries);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, String> deliveryKafkaTemplate(ProducerFactory<String, String> factory) {
        return new KafkaTemplate<>(factory);
    }
}
