-- Job Intelligence Engine (ji_*)

CREATE TABLE ji_jobs (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    created_by_user_id      UUID         NOT NULL,
    title                   VARCHAR(400) NOT NULL,
    company                 VARCHAR(300) NOT NULL,
    location                VARCHAR(300),
    description             TEXT         NOT NULL,
    apply_url               VARCHAR(1000),
    external_id             VARCHAR(500),
    normalized_title        VARCHAR(400),
    content_hash            VARCHAR(64)  NOT NULL,
    skills_json             TEXT,
    salary_min              INTEGER,
    salary_max              INTEGER,
    salary_currency         VARCHAR(8),
    experience_years_min    INTEGER,
    experience_years_max    INTEGER,
    remote_allowed          BOOLEAN      NOT NULL DEFAULT FALSE,
    visa_sponsorship        BOOLEAN      NOT NULL DEFAULT FALSE,
    seniority               VARCHAR(32),
    job_family              VARCHAR(64),
    classification_json     TEXT,
    ai_provider             VARCHAR(64),
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    duplicate_of_job_id     UUID,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_ji_jobs_tenant_hash UNIQUE (tenant_id, content_hash)
);

CREATE INDEX idx_ji_jobs_tenant ON ji_jobs (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ji_jobs_company ON ji_jobs (tenant_id, company) WHERE deleted_at IS NULL;
CREATE INDEX idx_ji_jobs_remote ON ji_jobs (tenant_id, remote_allowed) WHERE deleted_at IS NULL;
CREATE INDEX idx_ji_jobs_seniority ON ji_jobs (tenant_id, seniority) WHERE deleted_at IS NULL;
CREATE INDEX idx_ji_jobs_dup ON ji_jobs (duplicate_of_job_id) WHERE duplicate_of_job_id IS NOT NULL;

CREATE TABLE ji_job_matches (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    profile_id              UUID         NOT NULL,
    job_id                  UUID         NOT NULL REFERENCES ji_jobs (id) ON DELETE CASCADE,
    match_score             DOUBLE PRECISION NOT NULL,
    priority_score          DOUBLE PRECISION NOT NULL,
    interview_probability   DOUBLE PRECISION NOT NULL,
    rank_position           INTEGER      NOT NULL,
    missing_skills_json     TEXT,
    recommended_learning_json TEXT,
    explanation             TEXT,
    explanation_ai          TEXT,
    breakdown_json          TEXT,
    ai_provider             VARCHAR(64),
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_ji_match_profile_job UNIQUE (tenant_id, profile_id, job_id)
);

CREATE INDEX idx_ji_matches_profile ON ji_job_matches (tenant_id, profile_id, match_score DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_ji_matches_job ON ji_job_matches (job_id);

CREATE TABLE ji_ai_audit (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    job_id              UUID,
    match_id            UUID,
    action              VARCHAR(64)  NOT NULL,
    provider_id         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    request_id          VARCHAR(64),
    tokens_used         INTEGER,
    detail              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_ji_ai_audit_tenant ON ji_ai_audit (tenant_id, created_at DESC);
CREATE INDEX idx_ji_ai_audit_job ON ji_ai_audit (job_id);
