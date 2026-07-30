package com.aijobhunter.agent.runtime.domain.policy;

import java.time.Duration;

/**
 * Strategy for retrying failed agent or tool invocations.
 */
public interface RetryPolicy {

    /**
     * @param attemptNumber 1-based attempt that just failed
     * @param error         failure cause
     * @return true if another attempt should be made
     */
    boolean shouldRetry(int attemptNumber, Throwable error);

    /**
     * Backoff before the next attempt after the given failed attempt number.
     */
    Duration delayBeforeNextAttempt(int attemptNumber);

    /**
     * Maximum attempts including the first try.
     */
    int maxAttempts();
}
