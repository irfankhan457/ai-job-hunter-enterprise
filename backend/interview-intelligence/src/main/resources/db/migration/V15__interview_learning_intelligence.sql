-- Learning Intelligence Engine (Part 8): plan detail + readiness history.

ALTER TABLE ii_learning_items
    ADD COLUMN IF NOT EXISTS recommendation TEXT;

ALTER TABLE ii_learning_items
    ADD COLUMN IF NOT EXISTS rationale TEXT;

ALTER TABLE ii_learning_items
    ADD COLUMN IF NOT EXISTS source_gap_json TEXT;

ALTER TABLE ii_learning_items
    ADD COLUMN IF NOT EXISTS completed_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE ii_learning_items
    ADD COLUMN IF NOT EXISTS plan_version INTEGER NOT NULL DEFAULT 1;

CREATE TABLE IF NOT EXISTS ii_readiness_snapshots (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    overall_score       DOUBLE PRECISION NOT NULL,
    breakdown_json      TEXT         NOT NULL,
    explanation         TEXT,
    ai_provider         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    audit_id            UUID,
    generated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_ii_readiness_workspace
    ON ii_readiness_snapshots (workspace_id, generated_at DESC)
    WHERE deleted_at IS NULL;

CREATE TABLE IF NOT EXISTS ii_learning_progress (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    learning_item_id    UUID         REFERENCES ii_learning_items (id) ON DELETE SET NULL,
    event_type          VARCHAR(32)  NOT NULL,
    detail_json         TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_ii_learning_progress_workspace
    ON ii_learning_progress (workspace_id, created_at DESC);
