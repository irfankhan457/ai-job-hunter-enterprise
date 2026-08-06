-- Cover Letter Intelligence review / ATS / finalization (Phase 16.5 Part 5)

ALTER TABLE cl_workspaces
    ADD COLUMN IF NOT EXISTS final_version_id UUID,
    ADD COLUMN IF NOT EXISTS approved_by UUID,
    ADD COLUMN IF NOT EXISTS approved_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS approval_reason TEXT;

CREATE TABLE cl_reviews (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    version_id              UUID         NOT NULL,
    reviewer_user_id        UUID,
    review_type             VARCHAR(32)  NOT NULL,
    decision                VARCHAR(32),
    rating                  INTEGER,
    comment                 TEXT,
    findings_json           TEXT,
    scores_json             TEXT,
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    provider_id             VARCHAR(64),
    request_id              VARCHAR(64),
    tokens_used             INTEGER,
    confidence              DOUBLE PRECISION,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_reviews_workspace ON cl_reviews (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_reviews_tenant ON cl_reviews (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_reviews_version ON cl_reviews (version_id) WHERE deleted_at IS NULL;

CREATE TABLE cl_ats_evaluations (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    version_id              UUID         NOT NULL,
    overall_ats_score       DOUBLE PRECISION NOT NULL,
    keyword_density         DOUBLE PRECISION,
    section_completeness    DOUBLE PRECISION,
    formatting_quality      DOUBLE PRECISION,
    readability             DOUBLE PRECISION,
    length_score            DOUBLE PRECISION,
    action_verbs_score      DOUBLE PRECISION,
    duplicate_wording_score DOUBLE PRECISION,
    job_alignment           DOUBLE PRECISION,
    company_alignment       DOUBLE PRECISION,
    grammar_score           DOUBLE PRECISION,
    tone_score              DOUBLE PRECISION,
    missing_keywords_json   TEXT,
    metrics_json            TEXT,
    ai_explanation          TEXT,
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    provider_id             VARCHAR(64),
    request_id              VARCHAR(64),
    tokens_used             INTEGER,
    confidence              DOUBLE PRECISION,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_ats_workspace ON cl_ats_evaluations (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_ats_tenant ON cl_ats_evaluations (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_ats_version ON cl_ats_evaluations (version_id) WHERE deleted_at IS NULL;
