-- Part 9: production indexes for Interview Intelligence hot paths.
-- Supports list/history, expiry scans, readiness refresh, and multi-id batch loads.

CREATE INDEX IF NOT EXISTS idx_ii_questions_tenant_workspace
    ON ii_questions (tenant_id, workspace_id, rank_order)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_model_answers_tenant_question
    ON ii_model_answers (tenant_id, question_id)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_practice_tenant_workspace
    ON ii_practice_answers (tenant_id, workspace_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_practice_tenant_question
    ON ii_practice_answers (tenant_id, question_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_mock_sessions_status_updated
    ON ii_mock_sessions (status, updated_at)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_mock_sessions_status_started
    ON ii_mock_sessions (status, started_at)
    WHERE deleted_at IS NULL AND started_at IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_ii_mock_answers_tenant_session
    ON ii_mock_answers (tenant_id, session_id)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ii_prep_tenant_updated
    ON ii_prep_workspaces (tenant_id, updated_at DESC)
    WHERE deleted_at IS NULL AND status <> 'ARCHIVED';

CREATE INDEX IF NOT EXISTS idx_ii_learning_tenant_workspace_status
    ON ii_learning_items (tenant_id, workspace_id, status, priority)
    WHERE deleted_at IS NULL;
