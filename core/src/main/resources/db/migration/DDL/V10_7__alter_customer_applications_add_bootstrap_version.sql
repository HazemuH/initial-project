-- Purpose: Add bootstrap_version to customer_applications to lock UI schema version used at submit
-- Author: flyway
SET timezone = 'UTC';

ALTER TABLE IF EXISTS customer_applications
    ADD COLUMN IF NOT EXISTS bootstrap_version VARCHAR(64);

CREATE INDEX IF NOT EXISTS idx_customer_app_bootstrap_version
    ON customer_applications(bootstrap_version);


