-- Alter whistle report to match customer form fields
SET timezone = 'UTC';

ALTER TABLE IF EXISTS whistle_reports
    ADD COLUMN IF NOT EXISTS category VARCHAR(64),
    ADD COLUMN IF NOT EXISTS reported_person_name VARCHAR(128),
    ADD COLUMN IF NOT EXISTS reported_person_position VARCHAR(128),
    ADD COLUMN IF NOT EXISTS time_of_incident VARCHAR(128),
    ADD COLUMN IF NOT EXISTS location VARCHAR(256),
    ADD COLUMN IF NOT EXISTS chronology TEXT,
    ADD COLUMN IF NOT EXISTS nominal VARCHAR(64);

-- Backfill: copy subject → category if present (fallback), description → chronology
UPDATE whistle_reports SET category = COALESCE(category, 'Lainnya') WHERE category IS NULL;
UPDATE whistle_reports SET chronology = COALESCE(chronology, description) WHERE chronology IS NULL AND description IS NOT NULL;

-- Optionally drop old columns if they exist
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='whistle_reports' AND column_name='subject') THEN
        ALTER TABLE whistle_reports DROP COLUMN subject;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='whistle_reports' AND column_name='description') THEN
        ALTER TABLE whistle_reports DROP COLUMN description;
    END IF;
END $$;


