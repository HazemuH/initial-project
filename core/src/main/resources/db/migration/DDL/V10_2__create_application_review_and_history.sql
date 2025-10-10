-- Purpose: Store admin review draft per field and audit admin edits
-- Author: flyway
-- UTC required
SET timezone = 'UTC';

-- Draft review state per application (JSONB)
CREATE TABLE IF NOT EXISTS application_review_state (
    id VARCHAR(36) PRIMARY KEY,
    application_id VARCHAR(36) NOT NULL REFERENCES customer_applications(id) ON DELETE CASCADE,
    state_json JSONB NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64)
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_review_state_app ON application_review_state(application_id);

-- Admin edit history (non-sensitive changes applied to payload)
CREATE TABLE IF NOT EXISTS application_edit_history (
    id VARCHAR(36) PRIMARY KEY,
    application_id VARCHAR(36) NOT NULL REFERENCES customer_applications(id) ON DELETE CASCADE,
    path VARCHAR(512) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    note VARCHAR(512),
    actor VARCHAR(64),
    acted_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);
CREATE INDEX IF NOT EXISTS idx_edit_history_app ON application_edit_history(application_id);


