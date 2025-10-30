-- Add alternate supervisor column for BIOMEDILAB requirement
ALTER TABLE users ADD COLUMN IF NOT EXISTS alternate_supervisor_user_id VARCHAR(64);

