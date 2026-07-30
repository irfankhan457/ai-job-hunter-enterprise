package com.aijobhunter.agent.runtime.infrastructure.scheduler;

import com.aijobhunter.agent.runtime.application.port.SchedulerPort;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class ExecutorSchedulerPort implements SchedulerPort {

    private final ScheduledExecutorService executor;

    public ExecutorSchedulerPort() {
        this(Executors.newScheduledThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2), r -> {
            Thread t = new Thread(r, "agent-runtime-scheduler");
            t.setDaemon(true);
            return t;
        }));
    }

    public ExecutorSchedulerPort(ScheduledExecutorService executor) {
        this.executor = Objects.requireNonNull(executor);
    }

    @Override
    public CompletableFuture<Void> runAsync(Runnable task) {
        return CompletableFuture.runAsync(task, executor);
    }

    @Override
    public <T> CompletableFuture<T> supplyAsync(Callable<T> task) {
        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return task.call();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                executor);
    }

    @Override
    public ScheduledFuture<?> schedule(Runnable task, Duration delay) {
        long millis = delay == null ? 0 : Math.max(0, delay.toMillis());
        return executor.schedule(task, millis, TimeUnit.MILLISECONDS);
    }

    @Override
    public void shutdown() {
        executor.shutdownNow();
    }
}
