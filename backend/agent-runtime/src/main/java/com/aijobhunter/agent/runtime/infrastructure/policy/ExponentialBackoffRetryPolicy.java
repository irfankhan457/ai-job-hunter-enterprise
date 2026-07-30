package com.aijobhunter.agent.runtime.infrastructure.policy;

import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public final class ExponentialBackoffRetryPolicy implements RetryPolicy {

    private final int maxAttempts;
    private final Duration initialDelay;
    private final double multiplier;
    private final Duration maxDelay;
    private final Predicate<Throwable> retryable;

    public ExponentialBackoffRetryPolicy(
            int maxAttempts, Duration initialDelay, double multiplier, Duration maxDelay, Predicate<Throwable> retryable) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts >= 1");
        }
        this.maxAttempts = maxAttempts;
        this.initialDelay = Objects.requireNonNull(initialDelay);
        this.multiplier = multiplier <= 0 ? 2.0 : multiplier;
        this.maxDelay = maxDelay == null ? Duration.ofMinutes(1) : maxDelay;
        this.retryable = retryable == null ? t -> true : retryable;
    }

    public static ExponentialBackoffRetryPolicy of(int maxAttempts, Duration initialDelay) {
        return new ExponentialBackoffRetryPolicy(maxAttempts, initialDelay, 2.0, Duration.ofSeconds(30), t -> true);
    }

    public static ExponentialBackoffRetryPolicy retryOn(int maxAttempts, Duration initialDelay, Class<? extends Throwable>... types) {
        Set<Class<? extends Throwable>> set = Set.of(types);
        return new ExponentialBackoffRetryPolicy(
                maxAttempts,
                initialDelay,
                2.0,
                Duration.ofSeconds(30),
                t -> set.stream().anyMatch(c -> c.isInstance(t)));
    }

    @Override
    public boolean shouldRetry(int attemptNumber, Throwable error) {
        return attemptNumber < maxAttempts && retryable.test(error);
    }

    @Override
    public Duration delayBeforeNextAttempt(int attemptNumber) {
        long millis = (long) (initialDelay.toMillis() * Math.pow(multiplier, Math.max(0, attemptNumber - 1)));
        long capped = Math.min(millis, maxDelay.toMillis());
        return Duration.ofMillis(Math.max(0, capped));
    }

    @Override
    public int maxAttempts() {
        return maxAttempts;
    }
}
