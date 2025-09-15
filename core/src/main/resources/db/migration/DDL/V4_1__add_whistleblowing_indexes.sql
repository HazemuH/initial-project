-- V4_1 - Whistleblowing Indexes
SET timezone = 'UTC';

CREATE INDEX IF NOT EXISTS idx_whistle_status ON whistle_reports(status);
CREATE INDEX IF NOT EXISTS idx_whistle_product ON whistle_reports(product_category_id);
CREATE INDEX IF NOT EXISTS idx_whistle_created_at ON whistle_reports(created_at);
