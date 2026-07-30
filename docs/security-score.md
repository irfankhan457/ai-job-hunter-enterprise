# Security Score

**Role:** Security Engineer  
**Date:** 2026-07-31  
**Scope:** Full backend modular monolith (+ policy docs)

---

## Overall security score: **78 / 100** (Good)

| Band | Range |
|------|-------|
| Excellent | 90–100 |
| **Good** | **75–89** |
| Fair | 60–74 |
| Poor | &lt; 60 |

---

## OWASP Top 10 (2021) mapping

| # | Category | Score | Notes |
|---|----------|-------|-------|
| A01 | Broken Access Control | **8/10** | JWT + `@PreAuthorize`; tenant scoping; owner checks for candidate-only; elevated roles can access tenant peers (by design). |
| A02 | Cryptographic Failures | **8/10** | BCrypt passwords; refresh tokens SHA-256 at rest; JWT HMAC ≥32; no TLS config in app (edge-terminated). |
| A03 | Injection | **8/10** | JPA parameterized; no native SQL found; prompt vars sanitized; filename/header hardening applied. |
| A04 | Insecure Design | **7/10** | Dual Gen-1/Gen-2 stacks increase surface; virus scan / encryption ports exist but often no-op adapters. |
| A05 | Security Misconfiguration | **8/10** | Security headers (CSP, HSTS, XFO, nosniff); Swagger locked down in docker/prod; CSRF off (stateless JWT OK). |
| A06 | Vulnerable Components | **6/10** | Spring Boot parent manages versions; **no CI dependency CVE gate** (Trivy/Dependabot recommended). |
| A07 | Auth Failures | **8/10** | Short-lived access JWT; refresh rotation; rate-limited auth; ProductionSecurityGuard on secrets. |
| A08 | Software/Data Integrity | **7/10** | Stripe webhook HMAC; no signed artifact pipeline review in-repo. |
| A09 | Logging/Monitoring | **7/10** | Correlation id logging; actuator metrics admin-gated; no centralized SIEM wiring. |
| A10 | SSRF | **8/10** | AI HTTP targets configured base URLs; local storage path root-checked. |

**Weighted contribution ≈ 75–82 → overall 78.**

---

## Control deep-dive

### Authentication — **Strong**
- Stateless JWT (issuer-bound, HMAC).
- BCrypt password hashing.
- Refresh tokens hashed; logout revokes.
- Invalid Bearer tokens cleared without stack leak.

### Authorization — **Strong**
- Method security enabled (`@EnableMethodSecurity`).
- Controllers use `HAS_ORG_MEMBER` / `HAS_ORG_ADMIN`.
- Tenant id from JWT; repositories filter by tenant.
- Document/profile owner checks for non-elevated roles.

### Secret management — **Strong**
- No secret defaults in config.
- `SecretsManager` + `ProductionSecurityGuard` (length + placeholder detection).
- Env-only for JWT, DB, Redis, XAI, Stripe.

### Input validation — **Good**
- Jakarta `@Valid` / `@NotBlank` / `@Size` on major DTOs.
- Login password/email max length added (DoS/bcrypt).
- Some legacy DTOs still loosely sized (residual).

### File upload — **Good → Stronger after fixes**
- 25MB cap (service + servlet multipart).
- PDF/DOCX/TXT allow-list + magic bytes.
- Empty header no longer accepted as PDF/DOCX.
- Path-safe storage resolve; sanitized display/storage names.
- `Content-Disposition` injection hardened.
- Download token TTL capped at 24h.
- Residual: virus scanner is pluggable but often `NoOp` in default deploys.

### Prompt injection — **Moderate → Improved**
- Central `PromptSafety` on template variables.
- System prompts instruct models to ignore instructions in untrusted data.
- Residual: no hard isolation / tool-use sandbox (LLM residual risk remains).

### SQL injection — **Strong**
- Spring Data / JPQL only; no string-built native SQL found.

### XSS — **Good (API-first)**
- JSON APIs; generic errors avoid stack traces.
- CSP for any browser-served surface from API host.
- Residual: SPA XSS is frontend concern; API returns user-controlled strings (safe if SPA escapes).

### Dependency vulnerabilities — **Fair**
- Managed BOM via Spring Boot 4.1 parent.
- SpotBugs/PMD/Checkstyle configured but **`failOnError=false`** (advisory only).
- No automated CVE report in CI observed.

### Rate limiting — **Good**
- Auth + expanded AI-heavy Gen-2 paths.
- Redis-backed when enabled.

---

## Residual risks (not fixed — higher risk or product choices)

1. Wire real virus scanning / at-rest encryption for production documents.  
2. Add OWASP Dependency-Check or Trivy in CI and fail on high CVEs.  
3. Optional: move long AI calls out of DB transactions (pool exhaustion under abuse).  
4. Harden password policy (complexity) if product requires.  
5. Enable static analysis gates gradually (`failOnViolation=true` after baseline cleanup).

---

## Score change from this pass

| Before (est.) | After | Delta |
|---------------|-------|-------|
| ~74 | **78** | +4 from upload/header/prompt/rate-limit hardening |
```
