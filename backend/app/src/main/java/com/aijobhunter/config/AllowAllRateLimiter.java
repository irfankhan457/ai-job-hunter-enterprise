package com.aijobhunter.config;

import com.aijobhunter.common.port.RateLimiterPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Test/local fallback when Redis is disabled. Does not store counters in memory maps.
 * Production must set app.redis.enabled=true.
 */
@Component
@ConditionalOnProperty(name = "app.redis.enabled", havingValue = "false")
public class AllowAllRateLimiter implements RateLimiterPort {

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        return true;
    }
}
