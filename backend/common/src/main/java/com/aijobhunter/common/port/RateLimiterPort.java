package com.aijobhunter.common.port;

/**
 * Distributed rate limiting port. Implementations must not use unbounded in-memory maps.
 */
public interface RateLimiterPort {

    /**
     * @return true if the request is allowed under the limit for the key/window
     */
    boolean tryAcquire(String key, int limit, int windowSeconds);
}
