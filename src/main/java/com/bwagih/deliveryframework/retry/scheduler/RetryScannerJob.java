package com.bwagih.deliveryframework.retry.scheduler;

import com.bwagih.deliveryframework.retry.service.RetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class RetryScannerJob implements Job {
    private final RetryService retryService;

    @Override
    public void execute(JobExecutionContext ctx) {
        log.debug("RetryScannerJob triggered");
        retryService.processDueRetries();
    }
}
