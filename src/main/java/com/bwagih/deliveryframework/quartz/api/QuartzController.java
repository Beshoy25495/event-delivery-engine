package com.bwagih.deliveryframework.quartz.api;

import com.bwagih.deliveryframework.quartz.job.JobStatusResponse;
import com.bwagih.deliveryframework.quartz.job.MetricsJob;
import com.bwagih.deliveryframework.quartz.job.MetricsSnapshot;
import com.bwagih.deliveryframework.quartz.job.QuartzJobService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class QuartzController {

    private final QuartzJobService quartzJobService;

    @GetMapping(ApiConstants.JOBS)
    public ResponseEntity<List<JobStatusResponse>> listJobs() {
        return ResponseEntity.ok(quartzJobService.listAll());
    }

    @GetMapping(ApiConstants.JOBS + "/{jobName}")
    public ResponseEntity<JobStatusResponse> getJob(@PathVariable String jobName) {
        return ResponseEntity.ok(quartzJobService.getStatus(jobName));
    }

    @PostMapping(ApiConstants.JOBS + "/{jobName}/pause")
    public ResponseEntity<Void> pause(@PathVariable String jobName) {
        quartzJobService.pause(jobName); return ResponseEntity.ok().build();
    }

    @PostMapping(ApiConstants.JOBS + "/{jobName}/resume")
    public ResponseEntity<Void> resume(@PathVariable String jobName) {
        quartzJobService.resume(jobName); return ResponseEntity.ok().build();
    }

    @PostMapping(ApiConstants.JOBS + "/{jobName}/trigger")
    public ResponseEntity<Void> trigger(@PathVariable String jobName) {
        quartzJobService.triggerNow(jobName); return ResponseEntity.ok().build();
    }

    @GetMapping(ApiConstants.METRICS)
    public ResponseEntity<MetricsSnapshot> metrics() {
        MetricsSnapshot snap = MetricsJob.getLatest();
        return snap == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(snap);
    }
}
