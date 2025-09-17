-- V5_3 - Create whistle report status history table
SET timezone = 'UTC';

CREATE TABLE IF NOT EXISTS whistle_report_status_history (
    id VARCHAR(64) PRIMARY KEY,
    report_id VARCHAR(64) NOT NULL,
    from_status VARCHAR(16) NOT NULL,
    to_status VARCHAR(16) NOT NULL,
    note TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64)
);

CREATE INDEX IF NOT EXISTS idx_whistle_hist_report ON whistle_report_status_history(report_id);

