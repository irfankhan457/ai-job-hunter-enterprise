-- Cover Letter Intelligence optimization / quality scoring (Phase 16.5 Part 4)

CREATE TABLE cl_optimizations (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    source_version_id       UUID         NOT NULL,
    result_version_id       UUID,
    compare_version_id      UUID,
    overall_quality         DOUBLE PRECISION NOT NULL,
    job_alignment           DOUBLE PRECISION,
    company_alignment       DOUBLE PRECISION,
    skill_coverage          DOUBLE PRECISION,
    keyword_coverage        DOUBLE PRECISION,
    ats_compatibility       DOUBLE PRECISION,
    readability             DOUBLE PRECISION,
    professional_tone       DOUBLE PRECISION,
    length_score            DOUBLE PRECISION,
    grammar_confidence      DOUBLE PRECISION,
    improvement_score       DOUBLE PRECISION,
    quality_delta           DOUBLE PRECISION,
    suggestions_json        TEXT,
    comparison_json         TEXT,
    quality_scores_json     TEXT,
    mode                    VARCHAR(32),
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

CREATE INDEX idx_cl_optimizations_workspace ON cl_optimizations (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_optimizations_tenant ON cl_optimizations (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_optimizations_source ON cl_optimizations (source_version_id) WHERE deleted_at IS NULL;
