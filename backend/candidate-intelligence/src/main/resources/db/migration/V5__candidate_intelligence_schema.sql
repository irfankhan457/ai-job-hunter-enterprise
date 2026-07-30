-- Candidate Intelligence analysis results (ci_*). Profile data sourced from Profile Intelligence only.

CREATE TABLE ci_analyses (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    profile_id              UUID         NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    primary_domain          VARCHAR(80),
    primary_role            VARCHAR(120),
    seniority               VARCHAR(32),
    specialization          VARCHAR(120),
    career_strength_score   DOUBLE PRECISION NOT NULL,
    profile_quality_score   DOUBLE PRECISION NOT NULL,
    resume_completeness     DOUBLE PRECISION NOT NULL,
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    ai_provider             VARCHAR(64),
    report_json             TEXT         NOT NULL,
    explanation             TEXT,
    audit_json              TEXT,
    duration_ms             BIGINT       NOT NULL,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ci_analyses_tenant ON ci_analyses (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ci_analyses_profile ON ci_analyses (profile_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ci_analyses_owner ON ci_analyses (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ci_analyses_status ON ci_analyses (tenant_id, status) WHERE deleted_at IS NULL;

CREATE TABLE ci_ai_audit (
    id                  UUID PRIMARY KEY,
    analysis_id         UUID         NOT NULL REFERENCES ci_analyses (id) ON DELETE CASCADE,
    tenant_id           UUID         NOT NULL,
    action              VARCHAR(64)  NOT NULL,
    provider_id         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    request_id          VARCHAR(64),
    tokens_used         INTEGER,
    detail              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_ci_ai_audit_analysis ON ci_ai_audit (analysis_id, created_at DESC);
