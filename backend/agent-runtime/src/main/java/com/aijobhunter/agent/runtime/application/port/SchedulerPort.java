package com.aijobhunter.agent.runtime.application.port;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledFuture;

/**
 * Abstraction over delayed/async scheduling for the runtime.
 */
public interface SchedulerPort {

    CompletableFuture<Void> runAsync(Runnable task);

    <T> CompletableFuture<T> supplyAsync(Callable<T> task);

    ScheduledFuture<?> schedule(Runnable task, Duration delay);

    void shutdown();
}
