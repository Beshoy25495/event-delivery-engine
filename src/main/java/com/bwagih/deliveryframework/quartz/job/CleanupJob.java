package com.bwagih.deliveryframework.quartz.job;

import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.domain.repository.IdempotencyRecordRepository;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class CleanupJob implements Job {

    @Value("${delivery.cleanup.event-retention-days:30}")        private int eventDays;
    @Value("${delivery.cleanup.idempotency-retention-days:30}")  private int idemDays;

    private final DeliveryEventRepository     eventRepository;
    private final IdempotencyRecordRepository idempotencyRepository;

    @Override
    @Transactional
    public void execute(JobExecutionContext ctx) {
        Instant eventCutoff = Instant.now().minus(eventDays, ChronoUnit.DAYS);
        int events = eventRepository.deleteOldTerminalEvents(
                DeliveryStatus.SUCCESS, DeliveryStatus.DEAD, eventCutoff);
        int idem = idempotencyRepository.deleteExpiredRecords(
                Instant.now().minus(idemDays, ChronoUnit.DAYS));
        log.info("CleanupJob: deleted {} events, {} idempotency records", events, idem);
    }
}
