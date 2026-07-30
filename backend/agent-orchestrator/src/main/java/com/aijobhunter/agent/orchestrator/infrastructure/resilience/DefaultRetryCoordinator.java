package com.aijobhunter.agent.orchestrator.infrastructure.resilience;

import com.aijobhunter.agent.orchestrator.application.port.RetryCoordinator;
import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import com.aijobhunter.agent.runtime.infrastructure.policy.NoRetryPolicy;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;

public final class DefaultRetryCoordinator implements RetryCoordinator {

    @Override
    public <T> T execute(Supplier<T> action, RetryPolicy policy) {
        Objects.requireNonNull(action, "action");
        RetryPolicy p = policy == null ? NoRetryPolicy.INSTANCE : policy;
        int attempt = 0;
        RuntimeException last = null;
        while (true) {
            attempt++;
            try {
                return action.get();
            } catch (RuntimeException ex) {
                last = ex;
                if (!p.shouldRetry(attempt, ex)) {
                    throw ex;
                }
                Duration delay = p.delayBeforeNextAttempt(attempt);
                if (!delay.isZero() && !delay.isNegative()) {
                    try {
                        Thread.sleep(delay.toMillis());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw ex;
                    }
                }
            }
        }
    }
}
