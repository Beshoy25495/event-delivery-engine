package com.bwagih.deliveryframework.infrastructure.quartz;

import com.bwagih.deliveryframework.quartz.job.CleanupJob;
import com.bwagih.deliveryframework.quartz.job.MetricsJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * QuartzConfig
 *
 * Registers CleanupJob and MetricsJob with the Quartz scheduler.
 *
 * RetryScannerJob is intentionally NOT registered here.
 * It belongs to the retry module and is registered in RetryConfig.
 * Each module owns its own job registration — this keeps module
 * boundaries clean.
 *
 * Spring Boot's Quartz auto-configuration picks up all JobDetail and
 * Trigger beans automatically — no XML or manual scheduler wiring needed.
 *
 * ─────────────────────────────────────────────────────────────────
 * Job schedules (all configurable via application.properties):
 *
 *   CleanupJob:
 *     delivery.cleanup.cron  (default: "0 0 2 * * ?"  — daily at 02:00)
 *     Run daily at low-traffic hours. The delete queries can be slow
 *     on large tables — off-peak scheduling reduces impact on delivery.
 *
 *   MetricsJob:
 *     delivery.metrics.interval-ms  (default: 60000 — every 60 seconds)
 *     Frequent enough for dashboards; cheap enough not to matter.
 * ─────────────────────────────────────────────────────────────────
 */
@Configuration
public class QuartzConfig {

    @Value("${delivery.cleanup.cron:0 0 2 * * ?}")
    private String cleanupCron;

    @Value("${delivery.metrics.interval-ms:60000}")
    private long metricsIntervalMs;

    // ── CleanupJob ────────────────────────────────────────────

    @Bean
    public JobDetail cleanupJobDetail() {
        return JobBuilder.newJob(CleanupJob.class)
                .withIdentity("cleanupJob")
                .storeDurably()
                .build();
    }

    /**
     * Cron trigger — runs at a specific time of day, not on a fixed interval.
     * Default: 02:00 every night.
     * Cron format: seconds minutes hours day-of-month month day-of-week
     */
    @Bean
    public Trigger cleanupJobTrigger(JobDetail cleanupJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(cleanupJobDetail)
                .withIdentity("cleanupJobTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(cleanupCron))
                .build();
    }

    // ── MetricsJob ────────────────────────────────────────────

    @Bean
    public JobDetail metricsJobDetail() {
        return JobBuilder.newJob(MetricsJob.class)
                .withIdentity("metricsJob")
                .storeDurably()
                .build();
    }

    /**
     * Simple interval trigger — runs every N milliseconds.
     * Default: every 60 seconds.
     */
    @Bean
    public Trigger metricsJobTrigger(JobDetail metricsJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(metricsJobDetail)
                .withIdentity("metricsJobTrigger")
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInMilliseconds(metricsIntervalMs)
                                .repeatForever()
                )
                .build();
    }
}
