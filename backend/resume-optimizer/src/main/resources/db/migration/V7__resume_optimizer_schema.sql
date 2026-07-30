-- Resume Optimizer (ro_*). Never mutates profile-intelligence rows.

CREATE TABLE ro_optimizations (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    profile_id              UUID         NOT NULL,
    job_id                  UUID         NOT NULL,
    version_number          INTEGER      NOT NULL,
    parent_optimization_id  UUID,
    status                  VARCHAR(32)  NOT NULL,
    rolled_back             BOOLEAN      NOT NULL DEFAULT FALSE,
    score_before            DOUBLE PRECISION NOT NULL,
    score_after             DOUBLE PRECISION NOT NULL,
    score_delta             DOUBLE PRECISION NOT NULL,
    keyword_coverage_before DOUBLE PRECISION NOT NULL,
    keyword_coverage_after  DOUBLE PRECISION NOT NULL,
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    ai_provider             VARCHAR(64),
    original_snapshot_json  TEXT         NOT NULL,
    optimized_resume_json   TEXT         NOT NULL,
    change_report_json      TEXT         NOT NULL,
    recommendations_json    TEXT,
    explanation             TEXT,
    export_format           VARCHAR(32),
    export_payload          TEXT,
    metrics_json            TEXT,
    duration_ms             BIGINT       NOT NULL,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_ro_opt_profile_job_ver UNIQUE (tenant_id, profile_id, job_id, version_number)
);

CREATE INDEX idx_ro_opt_tenant ON ro_optimizations (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ro_opt_profile ON ro_optimizations (tenant_id, profile_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_ro_opt_job ON ro_optimizations (job_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ro_opt_parent ON ro_optimizations (parent_optimization_id);

CREATE TABLE ro_ai_audit (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    optimization_id     UUID         NOT NULL REFERENCES ro_optimizations (id) ON DELETE CASCADE,
    action              VARCHAR(64)  NOT NULL,
    provider_id         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    request_id          VARCHAR(64),
    tokens_used         INTEGER,
    detail              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_ro_ai_audit_opt ON ro_ai_audit (optimization_id, created_at DESC);
