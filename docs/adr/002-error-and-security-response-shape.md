# ADR 002: Unified problem-detail errors

## Status

Accepted

## Context

API exceptions used a rich `ProblemDetailResponse`, while Spring Security entry points and rate limiting returned a smaller JSON map — inconsistent clients and monitoring.

## Decision

All HTTP error surfaces (global advice, authentication entry point, access denied, rate limit) write the same problem-style body via `ProblemDetailWriter` (`code`, `title`, `detail`, `status`, `path`, `correlationId`, optional field errors).

## Consequences

- Clients parse one error schema.  
- Correlation IDs appear on filter-level failures.
