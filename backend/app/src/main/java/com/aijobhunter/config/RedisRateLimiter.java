package com.aijobhunter.config;

import com.aijobhunter.common.port.RateLimiterPort;
import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis-backed fixed-window rate limiter (INCR + EXPIRE). No in-memory state.
 */
@Component
@ConditionalOnProperty(name = "app.redis.enabled", havingValue = "true", matchIfMissing = true)
public class RedisRateLimiter implements RateLimiterPort {

    private static final String KEY_PREFIX = "aijh:ratelimit:";

    private final StringRedisTemplate redis;

    public RedisRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        if (key == null || key.isBlank() || limit <= 0) {
            return false;
        }
        String redisKey = KEY_PREFIX + key;
        Long count = redis.opsForValue().increment(redisKey);
        if (count == null) {
            return false;
        }
        if (count == 1L) {
            redis.expire(redisKey, Duration.ofSeconds(Math.max(1, windowSeconds)));
        }
        return count <= limit;
    }
}
