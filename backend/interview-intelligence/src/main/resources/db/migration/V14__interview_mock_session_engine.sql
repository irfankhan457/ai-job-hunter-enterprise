-- Mock interview session engine (Part 7): progress + summary fields.

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS summary_json TEXT;

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS current_ordinal INTEGER NOT NULL DEFAULT 0;

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS question_count INTEGER NOT NULL DEFAULT 0;

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS answered_count INTEGER NOT NULL DEFAULT 0;

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS total_time_sec INTEGER;

ALTER TABLE ii_mock_sessions
    ADD COLUMN IF NOT EXISTS paused_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE ii_mock_answers
    ADD COLUMN IF NOT EXISTS practice_answer_id UUID;

ALTER TABLE ii_mock_answers
    ADD COLUMN IF NOT EXISTS category VARCHAR(32);

CREATE INDEX IF NOT EXISTS idx_ii_mocks_owner
    ON ii_mock_sessions (tenant_id, owner_user_id, created_at DESC)
    WHERE deleted_at IS NULL;
