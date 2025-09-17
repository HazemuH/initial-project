-- V5_4 - Add latest admin note to whistle_reports
SET timezone = 'UTC';

ALTER TABLE whistle_reports
ADD COLUMN IF NOT EXISTS admin_note TEXT;

