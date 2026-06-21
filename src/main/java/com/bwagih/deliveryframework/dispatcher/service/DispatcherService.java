package com.bwagih.deliveryframework.dispatcher.service;

import com.bwagih.deliveryframework.delivery.service.DeliveryService;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.infrastructure.dispatcher.PartitionResolver;
import com.bwagih.deliveryframework.infrastructure.dispatcher.QuotaManager;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DispatcherService {

    @Value("${delivery.dispatcher.batch-size:50}")
    private int batchSize;

    private final DeliveryEventRepository eventRepository;
    private final DeliveryService         deliveryService;
    private final QuotaManager            quotaManager;
    private final PartitionResolver       partitionResolver;

    public void dispatch() {
        List<DeliveryEventEntity> pending = eventRepository
                .findPendingEvents(DeliveryStatus.PENDING, batchSize);

        if (pending.isEmpty()) return;

        log.info("Dispatcher: processing {} pending events", pending.size());
        pending.forEach(this::tryClaimAndDispatch);
    }

    @Transactional
    public void tryClaimAndDispatch(DeliveryEventEntity event) {
        try {
            String endpointId = event.getEndpoint().getId();

            if (!partitionResolver.isOwnedByThisNode(endpointId)) return;

            int claimed = eventRepository.claimEvent(
                    event.getId(), DeliveryStatus.PENDING, DeliveryStatus.IN_PROGRESS, Instant.now());

            if (claimed == 0) return;

            if (!quotaManager.isAllowed(endpointId)) {
                log.warn("Dispatcher: quota exceeded endpoint={}", endpointId);
                return;
            }

            deliveryService.submit(event);

        } catch (OptimisticLockingFailureException ex) {
            log.debug("Dispatcher: optimistic lock lost for event={}", event.getId());
        } catch (Exception ex) {
            log.error("Dispatcher: error for event={}", event.getId(), ex);
        }
    }
}
