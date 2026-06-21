package com.bwagih.deliveryframework.infrastructure.async;

import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Value("${delivery.async.core-pool-size:4}")   private int corePoolSize;
    @Value("${delivery.async.max-pool-size:16}")    private int maxPoolSize;
    @Value("${delivery.async.queue-capacity:100}")  private int queueCapacity;

    @Bean(name = ApiConstants.DELIVERY_TASK_EXECUTOR)
    public Executor deliveryTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("delivery-worker-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
