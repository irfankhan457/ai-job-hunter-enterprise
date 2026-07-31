package com.aijobhunter.interviewintelligence.application.port;

import java.time.Duration;

/**
 * Multi-instance job coordination: at most one holder of a named lease at a time.
 */
public interface SchedulerLockPort {

    /**
     * Attempts to acquire {@code lockName} for {@code lease}. Returns true if this instance holds the lock.
     */
    boolean tryAcquire(String lockName, Duration lease);

    /**
     * Releases the lock if held by this instance.
     */
    void release(String lockName);
}
