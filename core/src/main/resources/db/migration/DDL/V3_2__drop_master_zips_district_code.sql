-- V9_4 - Drop obsolete district_code from master_zips (UTC)
-- Deprecation cleanup: remove FK, index, and column added earlier
SET timezone = 'UTC';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_zips_district_code'
    ) THEN
        ALTER TABLE master_zips DROP CONSTRAINT fk_master_zips_district_code;
    END IF;
END $$;

DROP INDEX IF EXISTS idx_master_zips_district_code;

ALTER TABLE IF EXISTS master_zips
    DROP COLUMN IF EXISTS district_code;


