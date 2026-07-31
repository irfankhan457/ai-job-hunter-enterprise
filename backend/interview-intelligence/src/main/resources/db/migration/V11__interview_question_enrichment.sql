-- AI enrichment for deterministic interview questions (original body is never replaced).

CREATE TABLE ii_question_enrichments (
    id                          UUID PRIMARY KEY,
    tenant_id                   UUID         NOT NULL,
    question_id                 UUID         NOT NULL UNIQUE REFERENCES ii_questions (id) ON DELETE CASCADE,
    workspace_id                UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    improved_wording            TEXT,
    follow_ups_json             TEXT,
    interview_hints_json        TEXT,
    discussion_topics_json      TEXT,
    difficulty_explanation      TEXT,
    question_intent             TEXT,
    confidence                  VARCHAR(16)  NOT NULL,
    ai_provider                 VARCHAR(64),
    prompt_name                 VARCHAR(120),
    prompt_version              VARCHAR(32),
    audit_id                    UUID,
    generated_at                TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at                  TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_enrichment_workspace
    ON ii_question_enrichments (workspace_id, generated_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_ii_enrichment_question
    ON ii_question_enrichments (question_id)
    WHERE deleted_at IS NULL;
