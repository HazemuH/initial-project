-- Purpose: Add standard audit columns to application_edit_history to align with BaseEntity
-- Rationale: Entity extends BaseEntity which maps created_at/by and updated_at/by
-- Author: flyway
-- Notes: Backfill created_at from acted_at where available. UTC enforced.
SET timezone = 'UTC';

-- Add columns if missing (idempotent)
ALTER TABLE IF EXISTS application_edit_history
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(64),
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(64);

-- Backfill created_at from acted_at when created_at is null
UPDATE application_edit_history
SET created_at = acted_at
WHERE created_at IS NULL AND acted_at IS NOT NULL;

-- Ensure updated_at at least mirrors created_at when null
UPDATE application_edit_history
SET updated_at = created_at
WHERE updated_at IS NULL AND created_at IS NOT NULL;

-- Optional: set created_by/updated_by to actor if empty
UPDATE application_edit_history
SET created_by = COALESCE(created_by, actor),
    updated_by = COALESCE(updated_by, actor)
WHERE actor IS NOT NULL;


