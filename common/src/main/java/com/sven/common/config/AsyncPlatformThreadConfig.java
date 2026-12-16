package com.sven.common.config;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;

import org.slf4j.MDC;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.sven.common.constant.AppConstant;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableAsync
@Slf4j
public class AsyncPlatformThreadConfig implements AsyncConfigurer {

    @Override
    @Nullable
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("AsyncTask-");
        executor.setWaitForTasksToCompleteOnShutdown(true); // 等待队列任务执行完成
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    // 自定义异常处理器
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new CustomAsyncExceptionHandler();
    }

    static class CustomAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

        @Override
        public void handleUncaughtException(Throwable ex, Method method, Object... params) {
            log.error("Asynctask exception", ex);
        }
    }

    // 异步线程传递MDC
    static class AsyncThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {
        @Override
        public <T> Future<T> submit(Callable<T> task) {
            Map<String, String> context = MDC.getCopyOfContextMap();

            return super.submit(() -> {
                try {
                    submitBefore(context);
                    return task.call();
                } finally {
                    submitAfter();
                }
            });
        }

        private void submitBefore(Map<String, String> context) {
            if (context.containsKey(AppConstant.TRACE_ID)) {
                MDC.setContextMap(context);
            } else {
                MDC.put("traceId", UUID.randomUUID().toString().replaceAll("-", "").toUpperCase());
            }
        }

        private void submitAfter() {
            try {
                MDC.clear();
            } catch (Exception ex) {
                // ignore
            }
        }
    }
}
