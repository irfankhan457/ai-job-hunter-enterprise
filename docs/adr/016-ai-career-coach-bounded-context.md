# ADR 016: AI Career Coach bounded context

## Status

Accepted (Part 6 — production hardening / release certification)

## Context

Phase 16.4 requires a dedicated career coaching capability (goals, roadmaps, milestones, recommendations, progress tracking) that orchestrates Profile, Candidate Intelligence, Interview Intelligence, Analytics, and AI Platform — without embedding that orchestration into existing BCs.

## Decision

1. **`backend/ai-career-coach`** is a Gen-2 hexagonal Maven module (`com.aijobhunter.aicareercoach`).
2. **Aggregate root:** `CareerCoachWorkspace` (tenant + owner scoped); child entities: goals, roadmaps, milestones, recommendations, action items, progress metrics, AI audit.
3. **ACL:** application/domain use local snapshot ports only; infrastructure adapters map foreign BCs and `AIChatGateway`.
4. **AI:** deterministic engines first; AI enriches narrative only via prompts  
   `career.coach.analysis` / `career.coach.roadmap` / `career.coach.progress` **v1.0.0**.
5. **REST:** `/api/v1/ai-career-coach/**` owned exclusively by this BC.
6. **Persistence:** Flyway **V21** (`cc_*`), soft-delete, optimistic locking (`row_version`).
7. **Events:** domain events registered on aggregates; application service publishes via `DomainEventPublisher` after persistence.
8. **ArchUnit:** application/domain must not import foreign BC packages (guarded in `ArchitectureTest`).

## Consequences

- **Positive:** Clear coach BC; safe multi-horizon coaching without schema coupling to II/CI/Analytics write models.
- **Negative:** Cross-BC read fan-out on dashboard/progress (N+1 risk); AI still invoked inside `@Transactional` write paths (shared Gen-2 pattern; future isolation recommended).
- **Follow-up:** Angular UI; optional async AI enrichment outside DB transactions; progress metric retention policy.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Extend Interview Intelligence learning | Interview prep ≠ multi-horizon career coaching |
| Store coach data only in Analytics | Analytics is a read model, not a write aggregate |
| Direct OpenAI SDK from coach module | Violates ai-platform-only AI policy |
