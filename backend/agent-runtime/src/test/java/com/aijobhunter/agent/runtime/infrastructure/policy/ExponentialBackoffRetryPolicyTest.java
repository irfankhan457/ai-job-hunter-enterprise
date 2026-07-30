package com.aijobhunter.agent.runtime.infrastructure.policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class ExponentialBackoffRetryPolicyTest {

    @Test
    void retriesUntilMaxAttempts() {
        var policy = ExponentialBackoffRetryPolicy.of(3, Duration.ofMillis(10));
        assertTrue(policy.shouldRetry(1, new RuntimeException()));
        assertTrue(policy.shouldRetry(2, new RuntimeException()));
        assertFalse(policy.shouldRetry(3, new RuntimeException()));
        assertEquals(3, policy.maxAttempts());
        assertTrue(policy.delayBeforeNextAttempt(1).toMillis() >= 10);
    }
}
