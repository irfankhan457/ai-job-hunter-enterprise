# ADR 015: Analytics Dashboard bounded context

## Status

Accepted

## Context

Phase 16.3 needs an **executive analytics surface** spanning applications, interviews, companies, and recruiters without coupling each BC’s domain model into a god service or allowing cross-repository access.

## Decision

1. Add **`backend/analytics-dashboard`** as a Gen-2 hexagonal Maven module.  
2. Persist only **dashboard snapshots** (`ad_dashboard_snapshots`, Flyway **V20**).  
3. All live metrics are computed by `AnalyticsDashboardApplicationService` from **local ACL ports** implemented in infrastructure.  
4. Integrate Profile Intelligence, Job Intelligence, Application Management, Interview Intelligence, Company Intelligence, and Recruiter Intelligence **only via adapters**.  
5. Expose REST under `/api/v1/analytics-dashboard/**`.  
6. No Angular in this phase.

## Consequences

- **Positive:** Clear read model; ArchUnit-safe; export/history without denormalizing source BCs.  
- **Negative:** Live dashboard may fan out to many services (acceptable at current scale; cache later).  
- **Follow-up:** Pre-aggregated rollups / CQRS if latency requires.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| SQL joins across foreign tables | Violates modular monolith repository boundaries |
| Embed analytics inside Application Management | Incomplete interview/recruiter/company view |
| Direct repository access from analytics | Breaks hexagonal ACL rules |
