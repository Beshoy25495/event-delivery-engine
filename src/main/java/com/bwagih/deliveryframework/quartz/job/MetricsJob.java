package com.bwagih.deliveryframework.quartz.job;

import com.bwagih.deliveryframework.domain.repository.DeadLetterEventRepository;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class MetricsJob implements Job {

    private final DeliveryEventRepository   eventRepository;
    private final DeadLetterEventRepository dlqRepository;

    private static final AtomicReference<MetricsSnapshot> LATEST = new AtomicReference<>();

    @Override
    @Transactional(readOnly = true)
    public void execute(JobExecutionContext ctx) {
        MetricsSnapshot snap = MetricsSnapshot.builder()
                .capturedAt(Instant.now())
                .pending(eventRepository.countByStatus(DeliveryStatus.PENDING))
                .inProgress(eventRepository.countByStatus(DeliveryStatus.IN_PROGRESS))
                .success(eventRepository.countByStatus(DeliveryStatus.SUCCESS))
                .failed(eventRepository.countByStatus(DeliveryStatus.FAILED))
                .dead(eventRepository.countByStatus(DeliveryStatus.DEAD))
                .dlqUnreplayed(dlqRepository.countByReplayedAtIsNull())
                .dlqReplayed(dlqRepository.countByReplayedAtIsNotNull())
                .build();
        LATEST.set(snap);
        log.info("Metrics: pending={} failed={} dead={} dlqUnreplayed={}",
                snap.getPending(), snap.getFailed(), snap.getDead(), snap.getDlqUnreplayed());
    }

    public static MetricsSnapshot getLatest() { return LATEST.get(); }
}
