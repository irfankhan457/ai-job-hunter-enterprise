# Code Quality Score

**Role:** Security Engineer (quality sub-review)  
**Date:** 2026-07-31  
**Scope:** Backend multi-module Maven project

---

## Overall code quality score: **76 / 100** (Good)

| Dimension | Score | Weight | Weighted |
|-----------|------:|-------:|---------:|
| Architecture / SOLID | 80 | 25% | 20.0 |
| Maintainability / duplication | 74 | 20% | 14.8 |
| Test discipline | 78 | 20% | 15.6 |
| Static analysis posture | 62 | 15% | 9.3 |
| Consistency / style | 75 | 10% | 7.5 |
| Documentation | 82 | 10% | 8.2 |
| **Total** | | | **~76** |

---

## SpotBugs

| Item | Finding |
|------|---------|
| Plugin | `spotbugs-maven-plugin` 4.8.6.6 |
| Effort | Max |
| Threshold | High |
| Fail build | **No** (`failOnError=false`) |
| Assessment | Config present but non-gating; High threshold misses Medium findings |

**Score contribution: weak gate (not bad code evidence).**

---

## PMD

| Item | Finding |
|------|---------|
| Plugin | `maven-pmd-plugin` 3.26.0 |
| Fail on violation | **No** |
| Assessment | Advisory; no enforced ruleset customization observed |

---

## Checkstyle

| Item | Finding |
|------|---------|
| Plugin | `maven-checkstyle-plugin` 3.6.0 |
| Config | Google checks |
| Fail on error | **No** |
| Assessment | Style guidance only; dual-stack code may diverge in naming |

---

## SOLID

| Principle | Assessment |
|-----------|------------|
| **S**ingle responsibility | Strong in Gen-2 BCs (pipeline vs service vs adapter). |
| **O**pen/closed | Ports/adapters allow new AI providers without core rewrites. |
| **L**iskov | Provider adapters share `AbstractChatAdapter` reasonably. |
| **I**nterface segregation | Fine-grained ports (Blob, Mime, VirusScan, AI). |
| **D**ependency inversion | Application depends on ports; Spring wires adapters. |

**Friction:** Dual Gen-1 + Gen-2 stacks (`matching` vs `job-intelligence`, etc.) increase cognitive load and partial duplication — intentional migration posture, not accidental spaghetti.

---

## Code duplication

| Area | Notes |
|------|-------|
| Elevated-role checks | Repeated `ORG_OWNER`/`ORG_ADMIN`/`RECRUITER` lists across services |
| AI adapter shape | Similar failover + section parse in CI / RO adapters |
| H2 IT security stubs | Repeated permit-all filter chains in module tests |
| Profile snapshots | ACL adapters exist (good) but dual profile models remain |

**Severity:** Medium for long-term maintainability; not a security defect.

---

## Testing

- Unit tests for domain engines, JWT, webhooks, prompt safety (new).  
- Module H2 ITs for Gen-2 BCs.  
- ArchUnit present on app module.  
- Flyway Testcontainers when Docker available.  
- Jacoco agent configured (coverage gate not enforced as hard fail).

---

## Recommendations (quality only)

1. Extract `RoleChecks.isElevated(UserPrincipal)` to `common` (DRY).  
2. Shared abstract AI adapter helper for failover + section extract.  
3. Introduce a `quality` Maven profile that runs Checkstyle/PMD/SpotBugs with `failOnViolation=true` after a baseline suppressions file.  
4. Add Dependabot/Renovate + Trivy in CI.  
5. Gradually retire Gen-1 endpoints once clients move (reduces duplication surface).

---

## Related

- [security-score.md](./security-score.md)  
- [security-fix-summary.md](./security-fix-summary.md)
```
