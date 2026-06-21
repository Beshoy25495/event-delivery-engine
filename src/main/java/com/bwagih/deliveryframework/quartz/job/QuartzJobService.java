package com.bwagih.deliveryframework.quartz.job;

import com.bwagih.deliveryframework.shared.exception.DeliveryException;
import com.bwagih.deliveryframework.shared.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.quartz.*;
import org.quartz.impl.matchers.GroupMatcher;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuartzJobService {

    private final Scheduler scheduler;

    public List<JobStatusResponse> listAll() {
        try {
            List<JobStatusResponse> result = new ArrayList<>();
            for (JobKey key : scheduler.getJobKeys(GroupMatcher.anyJobGroup())) {
                result.add(buildStatus(key));
            }
            return result;
        } catch (SchedulerException ex) {
            throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Failed to list jobs", ex);
        }
    }

    public JobStatusResponse getStatus(String jobName) {
        try {
            JobKey key = JobKey.jobKey(jobName);
            if (!scheduler.checkExists(key))
                throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Job not found: " + jobName);
            return buildStatus(key);
        } catch (SchedulerException ex) {
            throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Failed to get status", ex);
        }
    }

    public void pause(String jobName) {
        try { scheduler.pauseJob(JobKey.jobKey(jobName)); }
        catch (SchedulerException ex) { throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Pause failed", ex); }
    }

    public void resume(String jobName) {
        try { scheduler.resumeJob(JobKey.jobKey(jobName)); }
        catch (SchedulerException ex) { throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Resume failed", ex); }
    }

    public void triggerNow(String jobName) {
        try { scheduler.triggerJob(JobKey.jobKey(jobName)); }
        catch (SchedulerException ex) { throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "Trigger failed", ex); }
    }

    private JobStatusResponse buildStatus(JobKey key) throws SchedulerException {
        List<? extends Trigger> triggers = scheduler.getTriggersOfJob(key);
        JobStatusResponse r = new JobStatusResponse();
        r.setJobName(key.getName());
        if (triggers.isEmpty()) { r.setState("NO_TRIGGER"); return r; }
        Trigger t = triggers.get(0);
        r.setTriggerName(t.getKey().getName());
        r.setState(scheduler.getTriggerState(t.getKey()).name());
        r.setPreviousFireAt(t.getPreviousFireTime() != null ? t.getPreviousFireTime().toInstant() : null);
        r.setNextFireAt(t.getNextFireTime() != null ? t.getNextFireTime().toInstant() : null);
        return r;
    }
}
