package com.aijobhunter.agent.orchestrator.infrastructure.resilience;

import com.aijobhunter.agent.orchestrator.application.port.TimeoutManager;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class DefaultTimeoutManager implements TimeoutManager {

    private final ExecutorService executor;

    public DefaultTimeoutManager() {
        this(Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "orch-timeout");
            t.setDaemon(true);
            return t;
        }));
    }

    public DefaultTimeoutManager(ExecutorService executor) {
        this.executor = executor;
    }

    @Override
    public <T> T runWithTimeout(Callable<T> task, Duration timeout) throws Exception {
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            return task.call();
        }
        Future<T> future = executor.submit(task);
        try {
            return future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException te) {
            future.cancel(true);
            throw te;
        } catch (ExecutionException ee) {
            Throwable c = ee.getCause();
            if (c instanceof Exception e) {
                throw e;
            }
            throw new RuntimeException(c);
        }
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
