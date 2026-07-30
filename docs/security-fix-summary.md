# Security Fix Summary

**Role:** Security Engineer  
**Date:** 2026-07-31  
**Policy:** Safe fixes only (no auth redesign, no API contract breaks, no feature work)

---

## Scores

| Report | Score |
|--------|------:|
| **Security** | **78 / 100** |
| **Code quality** | **76 / 100** |

Details: [security-score.md](./security-score.md), [code-quality-score.md](./code-quality-score.md).

---

## Fixes applied

### 1. Prompt injection hardening
| File | Change |
|------|--------|
| `ai-platform/.../PromptSafety.java` | **New** — strip control chars, neutralize nested `{{ }}`, truncate |
| `ai-platform/.../SimplePromptRenderer.java` | Sanitize all template variables |
| `AiPlatformJobIntelligenceAdapter` | System prompt: ignore instructions in untrusted data |
| `AiPlatformIntelligenceAdapter` | Same |
| `AiPlatformResumeOptimizerAdapter` | Same |
| `PromptSafetyTest` | Unit coverage |

### 2. File upload / download security
| File | Change |
|------|--------|
| `DocumentApplicationService` | Safe display name; storage segment sanitize; path component strip; safe `Content-Disposition` |
| `DocumentController` | Download link TTL capped **1 min – 24 h** |
| `MagicBytesMimeDetector` | Empty magic no longer accepted for PDF/DOCX |
| `application.yml` | Multipart max 25MB / request 26MB |
| `DocumentFilenameSecurityTest` | Unit coverage |

### 3. Input validation
| File | Change |
|------|--------|
| `LoginRequest` | `@Size(max=320)` email; `@Size(max=100)` password (bcrypt DoS bound) |

### 4. Rate limiting coverage
| File | Change |
|------|--------|
| `RateLimitFilter` | AI limits also cover Gen-2: job-intelligence, candidate-intelligence, resume-optimizer, resume-parser |
| `docs/SECURITY.md` | Document actual rate-limit paths + upload/prompt controls |

---

## Verified

```text
mvn -pl ai-platform,document-platform,identity -am test
  -Dtest=PromptSafety*,DocumentFilename*,JwtService*,MagicBytes*
  -Dsurefire.failIfNoSpecifiedTests=false
→ BUILD SUCCESS
```

Document Platform H2 ITs still green with filename/download behavior.

---

## Explicitly not changed

| Item | Reason |
|------|--------|
| CSRF re-enable | Stateless JWT API; SPA uses Bearer tokens |
| Real ClamAV / KMS encryption | Infra product choice; ports already exist |
| Dependency CVE auto-fail | Needs CI pipeline + baseline triage |
| SpotBugs/PMD fail-the-build | High noise until baseline suppressions |
| Password complexity rules | Product policy decision |
| Consolidate Gen-1/Gen-2 auth | Architecture migration, not a safe one-liner |

---

## Audit highlights (no code change required)

| Area | Status |
|------|--------|
| SQL injection | JPA/JPQL only — no native string SQL found |
| XSS (API) | Generic 500s; validation Problem Details; CSP headers |
| Secrets | Env-only; ProductionSecurityGuard |
| AuthN/Z | JWT + method security + tenant filters |
| Actuator | Health public; metrics/admin locked |
| Stripe webhook | HMAC verification present |

---

## Suggested next security sprint

1. CI: Trivy or OWASP Dependency-Check on `backend/pom.xml` tree.  
2. Production: enable real virus scan + encryption adapters.  
3. Extract shared elevated-role helper (quality + consistent authz).  
4. Optional: rate-limit by user id (not only IP) for authenticated AI.  
5. Turn on Checkstyle/PMD in a non-blocking CI job, then ratchet.

---

## Related policy

- [SECURITY.md](./SECURITY.md)
```
