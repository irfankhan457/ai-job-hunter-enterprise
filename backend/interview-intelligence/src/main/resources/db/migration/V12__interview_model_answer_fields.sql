-- Expand model answers for AI Model Answer Engine (Part 5).
-- Does not modify ii_questions or ii_question_enrichments.

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS workspace_id UUID REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS important_concepts_json TEXT;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS common_mistakes_json TEXT;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS follow_up_topics_json TEXT;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS suggested_duration_sec INTEGER;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS audit_id UUID;

ALTER TABLE ii_model_answers
    ADD COLUMN IF NOT EXISTS generated_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX IF NOT EXISTS idx_ii_model_answers_workspace
    ON ii_model_answers (workspace_id, generated_at DESC)
    WHERE deleted_at IS NULL;
