package com.bwagih.deliveryframework.delivery.service;

import com.bwagih.deliveryframework.audit.service.AuditService;
import com.bwagih.deliveryframework.delivery.factory.ChannelFactory;
import com.bwagih.deliveryframework.delivery.strategy.DeliveryChannel;
import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEndpointRepository;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.infrastructure.dispatcher.QuotaManager;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import com.bwagih.deliveryframework.shared.exception.DeliveryChannelException;
import com.bwagih.deliveryframework.shared.exception.EndpointNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Runs on a dedicated thread pool.
 * NO @Transactional here — each sub-step manages its own transaction.
 * Mixing @Async + @Transactional on the same method bypasses the TX proxy.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryWorker {

    private final ChannelFactory             channelFactory;
    private final DeliveryEndpointRepository endpointRepository;
    private final DeliveryEventRepository    eventRepository;
    private final AuditService               auditService;
    private final QuotaManager               quotaManager;

    @Async(ApiConstants.DELIVERY_TASK_EXECUTOR)
    public void deliver(DeliveryEventEntity event) {
        log.info("Worker: eventId={} endpoint={} attempt={}",
                event.getId(), event.getEndpoint().getId(), event.getAttemptCount() + 1);

        DeliveryEndpointEntity endpoint = loadEndpoint(event.getEndpoint().getId());
        DeliveryResult result = attempt(event, endpoint);

        auditService.recordAttempt(event, endpoint.getId(),
                event.getAttemptCount() + 1,
                result.isSuccess() ? DeliveryStatus.SUCCESS : DeliveryStatus.FAILED,
                result.getHttpStatus(), result.getErrorMessage(), result.getDurationMs());

        updateStatus(event.getId(), result);
        quotaManager.release(endpoint.getId());
    }

    private DeliveryEndpointEntity loadEndpoint(String endpointId) {
        return endpointRepository.findByIdAndEnabledTrue(endpointId)
                .orElseThrow(() -> new EndpointNotFoundException(endpointId));
    }

    private DeliveryResult attempt(DeliveryEventEntity event, DeliveryEndpointEntity endpoint) {
        DeliveryChannel ch = channelFactory.resolve(event.getChannel());
        long start = System.currentTimeMillis();
        try {
            ch.send(event, endpoint);
            long dur = System.currentTimeMillis() - start;
            log.info("Worker: SUCCESS eventId={} duration={}ms", event.getId(), dur);
            return DeliveryResult.success(null, dur);
        } catch (DeliveryChannelException ex) {
            long dur = System.currentTimeMillis() - start;
            log.warn("Worker: FAILED eventId={} http={} msg={}", event.getId(), ex.getHttpStatus(), ex.getMessage());
            return DeliveryResult.failure(ex.getHttpStatus(), ex.getMessage(), dur);
        } catch (Exception ex) {
            long dur = System.currentTimeMillis() - start;
            log.error("Worker: ERROR eventId={}", event.getId(), ex);
            return DeliveryResult.failure(null, ex.getMessage(), dur);
        }
    }

    private void updateStatus(String eventId, DeliveryResult result) {
        eventRepository.findById(eventId).ifPresent(entity -> {
            entity.setAttemptCount(entity.getAttemptCount() + 1);
            entity.setUpdatedAt(Instant.now());
            if (result.isSuccess()) {
                entity.setStatus(DeliveryStatus.SUCCESS);
                entity.setRetryStatus(RetryStatus.RECOVERED);
            } else {
                entity.setStatus(DeliveryStatus.FAILED);
                entity.setRetryStatus(RetryStatus.SCHEDULED);
            }
            eventRepository.save(entity);
        });
    }
}
