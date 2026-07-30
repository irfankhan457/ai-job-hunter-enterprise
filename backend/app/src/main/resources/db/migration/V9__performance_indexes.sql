-- Safe performance indexes for hot list/match/history paths (no data changes).

-- Job intelligence: list jobs by recency, soft-delete filters already partial
CREATE INDEX IF NOT EXISTS idx_ji_jobs_tenant_created
    ON ji_jobs (tenant_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ji_matches_profile_priority
    ON ji_job_matches (tenant_id, profile_id, priority_score DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_ji_matches_profile_rank
    ON ji_job_matches (tenant_id, profile_id, rank_position ASC)
    WHERE deleted_at IS NULL;

-- Resume optimizer history lookups by profile+job version already unique; speed owner lists
CREATE INDEX IF NOT EXISTS idx_ro_opt_owner
    ON ro_optimizations (tenant_id, owner_user_id, created_at DESC)
    WHERE deleted_at IS NULL;

-- Application management: link lookups for optimizer versions and status history
CREATE INDEX IF NOT EXISTS idx_am_app_optimization
    ON am_applications (resume_optimization_id)
    WHERE resume_optimization_id IS NOT NULL AND deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_am_app_status_updated
    ON am_applications (tenant_id, status, updated_at DESC)
    WHERE deleted_at IS NULL;

-- Candidate intelligence: latest analysis per profile
CREATE INDEX IF NOT EXISTS idx_ci_analyses_profile_created
    ON ci_analyses (tenant_id, profile_id, created_at DESC)
    WHERE deleted_at IS NULL;

-- Resume parser: latest parse per document
CREATE INDEX IF NOT EXISTS idx_rp_parse_document_created
    ON rp_parse_results (document_id, created_at DESC)
    WHERE deleted_at IS NULL;

-- Notifications unread filter (legacy Gen-1)
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread
    ON notifications (tenant_id, user_id, created_at DESC)
    WHERE read_at IS NULL;
