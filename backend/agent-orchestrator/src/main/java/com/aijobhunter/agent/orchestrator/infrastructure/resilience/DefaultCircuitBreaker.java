package com.aijobhunter.agent.orchestrator.infrastructure.resilience;

import com.aijobhunter.agent.orchestrator.application.port.CircuitBreaker;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple count-based circuit breaker per agent id.
 */
public final class DefaultCircuitBreaker implements CircuitBreaker {

    private final int failureThreshold;
    private final Duration openDuration;
    private final ConcurrentHashMap<String, BreakerState> states = new ConcurrentHashMap<>();

    public DefaultCircuitBreaker() {
        this(5, Duration.ofSeconds(30));
    }

    public DefaultCircuitBreaker(int failureThreshold, Duration openDuration) {
        this.failureThreshold = Math.max(1, failureThreshold);
        this.openDuration = openDuration == null ? Duration.ofSeconds(30) : openDuration;
    }

    @Override
    public boolean allow(AgentId agentId) {
        BreakerState s = states.computeIfAbsent(agentId.value(), k -> new BreakerState());
        synchronized (s) {
            if (s.state == State.OPEN) {
                if (Instant.now().isAfter(s.openedAt.plus(openDuration))) {
                    s.state = State.HALF_OPEN;
                    return true;
                }
                return false;
            }
            return true;
        }
    }

    @Override
    public void recordSuccess(AgentId agentId) {
        BreakerState s = states.computeIfAbsent(agentId.value(), k -> new BreakerState());
        synchronized (s) {
            s.failures.set(0);
            s.state = State.CLOSED;
        }
    }

    @Override
    public void recordFailure(AgentId agentId) {
        BreakerState s = states.computeIfAbsent(agentId.value(), k -> new BreakerState());
        synchronized (s) {
            int f = s.failures.incrementAndGet();
            if (f >= failureThreshold || s.state == State.HALF_OPEN) {
                s.state = State.OPEN;
                s.openedAt = Instant.now();
            }
        }
    }

    @Override
    public State state(AgentId agentId) {
        BreakerState s = states.get(agentId.value());
        return s == null ? State.CLOSED : s.state;
    }

    private static final class BreakerState {
        private final AtomicInteger failures = new AtomicInteger();
        private volatile State state = State.CLOSED;
        private volatile Instant openedAt = Instant.EPOCH;
    }
}
