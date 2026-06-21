package com.bwagih.deliveryframework.retry.service;

import com.bwagih.deliveryframework.dlq.service.DeadLetterService;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.retry.policy.RetryPolicy;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryService {

    private final DeliveryEventRepository eventRepository;
    private final RetryPolicy             retryPolicy;
    private final DeadLetterService       deadLetterService;

    public void processDueRetries() {
        Instant now = Instant.now();
        List<DeliveryEventEntity> due = eventRepository.findEventsReadyForRetry(
                DeliveryStatus.FAILED, RetryStatus.SCHEDULED, now);

        if (due.isEmpty()) return;
        log.info("RetryService: {} events due", due.size());
        due.forEach(e -> processOne(e, now));
    }

    @Transactional
    public void processOne(DeliveryEventEntity entity, Instant now) {
        try {
            if (retryPolicy.shouldRetry(entity)) {
                entity.setStatus(DeliveryStatus.PENDING);
                entity.setRetryStatus(RetryStatus.SCHEDULED);
                entity.setNextRetryAt(retryPolicy.nextRetryTime(entity, now));
                entity.setUpdatedAt(now);
                eventRepository.save(entity);
                log.info("RetryService: rescheduled event={} nextRetry={}", entity.getId(), entity.getNextRetryAt());
            } else {
                entity.setStatus(DeliveryStatus.DEAD);
                entity.setRetryStatus(RetryStatus.EXHAUSTED);
                entity.setUpdatedAt(now);
                eventRepository.save(entity);
                deadLetterService.moveToDeadLetter(entity, now);
                log.warn("RetryService: exhausted event={} → DLQ", entity.getId());
            }
        } catch (Exception ex) {
            log.error("RetryService: error processing event={}", entity.getId(), ex);
        }
    }
}
