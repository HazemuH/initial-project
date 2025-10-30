-- V9_2 - Add village_code to master_zips for linkage to villages (UTC)
SET timezone = 'UTC';

ALTER TABLE IF EXISTS master_zips
    ADD COLUMN IF NOT EXISTS village_code VARCHAR(64);

CREATE INDEX IF NOT EXISTS idx_master_zips_village_code ON master_zips(village_code);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_zips_village_code'
    ) THEN
        ALTER TABLE master_zips
            ADD CONSTRAINT fk_master_zips_village_code
            FOREIGN KEY (village_code) REFERENCES master_villages(code);
    END IF;
END $$;


