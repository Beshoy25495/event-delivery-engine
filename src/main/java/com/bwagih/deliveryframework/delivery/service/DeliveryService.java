package com.bwagih.deliveryframework.delivery.service;

import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {
    private final DeliveryWorker deliveryWorker;

    public void submit(DeliveryEventEntity event) {
        if (event == null) return;
        log.debug("Submitting eventId={}", event.getId());
        //TODO:: change it to publish across MQ (DeliveryEventKafkaPublisher),
        // then create a listener to deliver instead of the async way
        deliveryWorker.deliver(event);
    }
}
