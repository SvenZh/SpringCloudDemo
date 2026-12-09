package com.sven.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.task.SimpleAsyncTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class AsyncVirtualThreadConfig {
    @Bean
    @ConditionalOnProperty(name = "spring.threads.virtual.enabled", havingValue = "true")
    public SimpleAsyncTaskExecutor customTaskExecutor(SimpleAsyncTaskExecutorBuilder builder) {
        return builder.threadNamePrefix("virtual-thread").build();
    }
}
