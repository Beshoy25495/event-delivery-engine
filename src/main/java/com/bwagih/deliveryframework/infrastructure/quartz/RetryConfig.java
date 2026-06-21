package com.bwagih.deliveryframework.infrastructure.quartz;

import com.bwagih.deliveryframework.retry.scheduler.RetryScannerJob;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RetryConfig
 *
 * Registers RetryScannerJob with Quartz.
 *
 * The job detail and trigger are declared as Spring beans.
 * Spring Boot's Quartz auto-configuration detects them and registers
 * them in the Quartz scheduler automatically — no XML required.
 *
 * Configurable via application.properties:
 *   delivery.retry.scanner-interval-ms (default: 30000 — every 30 seconds)
 *
 * Why Quartz and not @Scheduled?
 *   @Scheduled is per-node. In a multi-node deployment each node would
 *   run the scanner independently, causing duplicate processing.
 *   Quartz with a JDBC JobStore ensures only one node runs the job at
 *   a time across the entire cluster.
 */
@Configuration
public class RetryConfig {

    @Value("${delivery.retry.scanner-interval-ms:30000}")
    private long scannerIntervalMs;

    @Bean
    public JobDetail retryScannerJobDetail() {
        return JobBuilder.newJob(RetryScannerJob.class)
                .withIdentity("retryScannerJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger retryScannerTrigger(JobDetail retryScannerJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(retryScannerJobDetail)
                .withIdentity("retryScannerTrigger")
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInMilliseconds(scannerIntervalMs)
                                .repeatForever()
                )
                .build();
    }
}
