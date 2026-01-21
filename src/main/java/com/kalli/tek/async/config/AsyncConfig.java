package com.kalli.tek.async.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Value("${async.executor.core-pool-size:4}")
    private int corePoolSize;
    
    @Value("${async.executor.max-pool-size:8}")
    private int maxPoolSize;
    
    @Value("${async.executor.queue-capacity:100}")
    private int queueCapacity;
    
    @Value("${async.executor.thread-name-prefix:async-worker-}")
    private String threadNamePrefix;
    
    @Value("${async.executor.keep-alive-seconds:60s}")
    private int keepAliveSeconds;

    @Bean(name = "asyncExecutor")
    public Executor asyncExecutor() {
        log.info("Creating async executor with core={}, max={}, queue={}", 
                corePoolSize, maxPoolSize, queueCapacity);
        
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        
        log.info("Async executor initialized successfully");
        return executor;
    }
    
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        log.info("Creating task executor for @Async methods");
        
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("task-worker-");
        executor.setKeepAliveSeconds(30);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        
        log.info("Task executor initialized successfully");
        return executor;
    }
    
    // Getter methods for configuration
    public int getCorePoolSize() {
        return corePoolSize;
    }
    
    public int getMaxPoolSize() {
        return maxPoolSize;
    }
    
    public int getQueueCapacity() {
        return queueCapacity;
    }
    
    public String getThreadNamePrefix() {
        return threadNamePrefix;
    }
    
    public int getKeepAliveSeconds() {
        return keepAliveSeconds;
    }
}

