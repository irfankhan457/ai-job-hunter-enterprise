-- Practice critique fields (Part 6). Does not modify questions, enrichments, or model answers.

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS workspace_id UUID REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS model_answer_id UUID;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS technical_score DOUBLE PRECISION;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS completeness_score DOUBLE PRECISION;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS communication_score DOUBLE PRECISION;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS evaluation_summary TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS strengths_json TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS weaknesses_json TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS missing_concepts_json TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS suggestions_json TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS follow_up_practice_json TEXT;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS confidence VARCHAR(16);

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS ai_provider VARCHAR(64);

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS prompt_name VARCHAR(120);

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS prompt_version VARCHAR(32);

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS audit_id UUID;

ALTER TABLE ii_practice_answers
    ADD COLUMN IF NOT EXISTS evaluated_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX IF NOT EXISTS idx_ii_practice_workspace
    ON ii_practice_answers (workspace_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_practice_author
    ON ii_practice_answers (tenant_id, author_user_id, created_at DESC)
    WHERE deleted_at IS NULL;
