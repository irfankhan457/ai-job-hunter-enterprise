package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import java.util.function.Supplier;

/**
 * Coordinates retries for a single logical operation using a {@link RetryPolicy}.
 */
public interface RetryCoordinator {

    <T> T execute(Supplier<T> action, RetryPolicy policy);
}
