-- V4_0 - Whistleblowing Tables
SET timezone = 'UTC';

CREATE TABLE IF NOT EXISTS whistle_reports (
    id VARCHAR(64) PRIMARY KEY,
    ticket_no VARCHAR(32) NOT NULL UNIQUE,
    product_category_id VARCHAR(64),
    reporter_name VARCHAR(128),
    reporter_email VARCHAR(128),
    reporter_phone VARCHAR(32),
    subject VARCHAR(256) NOT NULL,
    description TEXT NOT NULL,
    attachment_file_id VARCHAR(128),
    status VARCHAR(16) NOT NULL DEFAULT 'NEW', -- NEW, IN_PROGRESS, RESOLVED, REJECTED
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64)
);
