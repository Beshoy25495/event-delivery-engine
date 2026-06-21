package com.bwagih.deliveryframework.outbox.service;

import com.bwagih.deliveryframework.dispatcher.service.DispatcherService;
import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.entity.IdempotencyRecordEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.domain.repository.IdempotencyRecordRepository;
import com.bwagih.deliveryframework.shared.dto.request.PublishEventRequest;
import com.bwagih.deliveryframework.shared.dto.response.DeliveryResponse;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import com.bwagih.deliveryframework.shared.exception.DuplicateEventException;
import com.bwagih.deliveryframework.shared.utility.IdGenerator;
import com.bwagih.deliveryframework.shared.utility.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {

    private final DeliveryEventRepository   eventRepository;
    private final IdempotencyRecordRepository idempotencyRepository;
    private final EndpointService            endpointService;
    private final DispatcherService          dispatcherService;

    private final AtomicLong sequenceCounter = new AtomicLong(System.currentTimeMillis());

    @Transactional
    public DeliveryResponse publish(PublishEventRequest request) {
        String key = resolveKey(request);

        if (idempotencyRepository.existsByIdempotencyKey(key)) {
            throw new DuplicateEventException(key);
        }

        DeliveryEndpointEntity endpoint = endpointService.loadOrThrow(request.getEndpointId());

        String  eventId = IdGenerator.prefixed("evt");
        Instant now     = Instant.now();

        DeliveryEventEntity event = new DeliveryEventEntity();
        event.setId(eventId);
        event.setEndpoint(endpoint);
        event.setEventType(request.getEventType());
        event.setPayload(request.getPayload());
        event.setChannel(request.getChannel());
        event.setStatus(DeliveryStatus.PENDING);
        event.setRetryStatus(RetryStatus.NONE);
        event.setIdempotencyKey(key);
        event.setAttemptCount(0);
        event.setSequenceNumber(sequenceCounter.incrementAndGet());
        event.setEventVersion(1L);
        if (request.getMetadata() != null) event.setMetadataJson(JsonUtils.toJson(request.getMetadata()));
        eventRepository.save(event);

        IdempotencyRecordEntity idem = new IdempotencyRecordEntity();
        idem.setId(IdGenerator.prefixed("idem"));
        idem.setIdempotencyKey(key);
        idem.setEventId(eventId);
        idempotencyRepository.save(idem);

        log.info("Event published: id={} endpoint={} type={}", eventId, request.getEndpointId(), request.getEventType());

        dispatcherService.dispatch();

        return DeliveryResponse.builder()
                .eventId(eventId)
                .idempotencyKey(key)
                .status(DeliveryStatus.PENDING)
                .acceptedAt(now)
                .message("Event accepted for delivery")
                .build();
    }

    private String resolveKey(PublishEventRequest r) {
        return (r.getIdempotencyKey() != null && !r.getIdempotencyKey().isBlank())
                ? r.getIdempotencyKey() : IdGenerator.generate();
    }
}
