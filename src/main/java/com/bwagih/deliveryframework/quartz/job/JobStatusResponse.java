package com.bwagih.deliveryframework.quartz.job;

import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
public class JobStatusResponse implements Serializable {
    private String  jobName;
    private String  triggerName;
    private String  state;
    private Instant previousFireAt;
    private Instant nextFireAt;
}
