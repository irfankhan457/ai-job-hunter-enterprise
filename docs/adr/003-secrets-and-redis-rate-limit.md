# ADR 003: Secrets manager + Redis rate limiting

## Status

Accepted

## Context

Sample secrets and in-memory rate maps created production risk and multi-instance inconsistency.

## Decision

1. **No secret defaults** in main configuration; require environment variables.  
2. **`SecretsManager`** abstraction (`EnvironmentSecretsManager` default) for resolution and fail-fast checks.  
3. **`RateLimiterPort`** implemented by **`RedisRateLimiter`** (INCR/EXPIRE).  
4. Tests use `AllowAllRateLimiter` when `app.redis.enabled=false` (no counter map).  
5. Actuator metrics/Prometheus and Swagger require authentication; only health probes are public.

## Consequences

- Local/dev must supply `.env` (generator in `run-local.ps1`).  
- Compose fails without required secrets.  
- Horizontal scale shares rate limits via Redis.
