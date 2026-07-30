package com.aijobhunter.agent.runtime.infrastructure.policy;

import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import java.time.Duration;

public final class NoRetryPolicy implements RetryPolicy {

    public static final NoRetryPolicy INSTANCE = new NoRetryPolicy();

    private NoRetryPolicy() {
    }

    @Override
    public boolean shouldRetry(int attemptNumber, Throwable error) {
        return false;
    }

    @Override
    public Duration delayBeforeNextAttempt(int attemptNumber) {
        return Duration.ZERO;
    }

    @Override
    public int maxAttempts() {
        return 1;
    }
}
