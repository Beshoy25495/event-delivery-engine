package com.bwagih.deliveryframework.dlq.service;

import com.bwagih.deliveryframework.domain.entity.DeadLetterEventEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeadLetterEventRepository;
import com.bwagih.deliveryframework.shared.exception.EventNotFoundException;
import com.bwagih.deliveryframework.shared.utility.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeadLetterService {

    private final DeadLetterEventRepository dlqRepository;

    @Transactional
    public void moveToDeadLetter(DeliveryEventEntity entity, Instant now) {
        if (dlqRepository.findByOriginalEvent_Id(entity.getId()).isPresent()) {
            log.warn("DLQ: event={} already present, skipping", entity.getId());
            return;
        }
        DeadLetterEventEntity dlq = new DeadLetterEventEntity();
        dlq.setId(IdGenerator.prefixed("dlq"));
        dlq.setOriginalEvent(entity);
        dlq.setEndpointId(entity.getEndpoint().getId());
        dlq.setEventType(entity.getEventType());
        dlq.setPayload(entity.getPayload());
        dlq.setChannel(entity.getChannel());
        dlq.setTotalAttempts(entity.getAttemptCount());
        dlq.setDeadAt(now);
        dlqRepository.save(dlq);
        log.warn("DLQ: event={} after {} attempts", entity.getId(), entity.getAttemptCount());
    }

    @Transactional(readOnly = true)
    public List<DeadLetterEventEntity> findAll() { return dlqRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<DeadLetterEventEntity> findByEndpoint(String endpointId) {
        return dlqRepository.findByEndpointIdOrderByDeadAtDesc(endpointId);
    }

    @Transactional(readOnly = true)
    public List<DeadLetterEventEntity> findUnreplayed() { return dlqRepository.findByReplayedAtIsNull(); }

    @Transactional(readOnly = true)
    public Optional<DeadLetterEventEntity> findByOriginalEventId(String eventId) {
        return dlqRepository.findByOriginalEvent_Id(eventId);
    }
}
