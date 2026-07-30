# ADR 001: Modular hexagonal monolith

## Status

Accepted

## Context

AI Job Hunter Enterprise needs clear bounded contexts (identity, jobs, matching, applications, AI, billing) without the operational cost of microservices at current scale.

## Decision

1. Ship as a **Maven multi-module modular monolith** with a single deployable `app` module.  
2. Share a **kernel** (`common`) for ports, DDD primitives, security principal, and errors.  
3. Use **full hexagonal packaging** for complex domains (`applications`, `matching`).  
4. Allow **layered packaging** (`domain/repo/service/web`) for simpler CRUD contexts, provided they collaborate via **ports**, not concrete sibling modules.  
5. Cross-context reads/writes go through `common.port.*` only.  
6. Enforce critical forbidden dependencies with **ArchUnit**.

## Consequences

- **Positive:** Simple deploy, strong module boundaries, testable domain, ports enable DIP (e.g. AI behind `SkillExtractionPort` / `MatchExplanationPort`).  
- **Negative:** Not pure Clean Architecture (JPA entities may live in domain packages).  
- **Follow-up:** Prefer ports over concrete feature deps; batch query ports for list N+1 avoidance.
