-- Purpose: Add standard audit columns to application_review_state to align with BaseEntity
-- Rationale: Entity extends BaseEntity which maps created_at/by and updated_at/by
-- Author: flyway
-- Notes: Backfill created_at from existing updated_at; set created_by from updated_by when available. UTC enforced.
SET timezone = 'UTC';

-- Add columns if missing (idempotent)
ALTER TABLE IF EXISTS application_review_state
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(64);

-- Backfill created_at from updated_at when created_at is null
UPDATE application_review_state
SET created_at = updated_at
WHERE created_at IS NULL AND updated_at IS NOT NULL;

-- Backfill created_by from updated_by when created_by is null
UPDATE application_review_state
SET created_by = updated_by
WHERE created_by IS NULL AND updated_by IS NOT NULL;


