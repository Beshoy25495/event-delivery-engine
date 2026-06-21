package com.bwagih.deliveryframework.shared.constants;
public final class ApiConstants {
    private ApiConstants() {}
    public static final String BASE             = "/api/v1/delivery";
    public static final String PUBLISH          = BASE + "/publish";
    public static final String ENDPOINTS        = BASE + "/endpoints";
    public static final String AUDIT            = BASE + "/audit";
    public static final String DLQ              = BASE + "/dlq";
    public static final String REPLAY           = BASE + "/replay";
    public static final String JOBS             = BASE + "/jobs";
    public static final String METRICS          = BASE + "/metrics";
    public static final String SIMULATE         = BASE + "/simulate";
    public static final String SIMULATE_RECEIVE = SIMULATE + "/receive";
    public static final String DELIVERY_TASK_EXECUTOR = "deliveryTaskExecutor";
}
