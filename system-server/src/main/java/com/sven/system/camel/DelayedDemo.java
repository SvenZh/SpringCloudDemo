package com.sven.system.camel;

import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class DelayedDemo {
    public static void main(String[] args) throws Exception {
        DelayQueue<DelayedTask> delayQueue = new DelayQueue<>();

        delayQueue.add(new DelayedTask(() -> System.out.println("Task 1"), 5000));
        delayQueue.add(new DelayedTask(() -> System.out.println("Task 2"), 3000));
        delayQueue.add(new DelayedTask(() -> System.out.println("Task 3"), 7000));

        // 取出任务并执行
        while (!delayQueue.isEmpty()) {
            // 阻塞获取最先到期的任务
            DelayedTask task = delayQueue.take();
            if (task != null) {
                task.execute();
            }
        }
    }
}

class DelayedTask implements Delayed {

    private Runnable task;
    private long executeTime;

    public DelayedTask(Runnable task, long delay) {
        this.task = task;
        this.executeTime = System.currentTimeMillis() + delay;
    }

    // 任务到期时间（纳秒）
    @Override
    public int compareTo(Delayed o) {
        return Long.compare(this.executeTime, ((DelayedTask) o).executeTime);
    }

    // 剩余延迟时间：到期时间 - 当前时间
    @Override
    public long getDelay(TimeUnit unit) {
        return unit.convert(executeTime - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
    }

    public void execute() {
        task.run();
    }
}
