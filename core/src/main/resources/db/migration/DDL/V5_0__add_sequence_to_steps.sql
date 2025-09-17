-- V5_0 - Add sequence columns to step tables (UTC)
SET timezone = 'UTC';

-- Add nullable first to avoid immediate constraint issues, then backfill and set NOT NULL
ALTER TABLE IF EXISTS product_eligibility_steps
    ADD COLUMN IF NOT EXISTS sequence INTEGER;

ALTER TABLE IF EXISTS product_variant_steps
    ADD COLUMN IF NOT EXISTS sequence INTEGER;

-- Backfill from existing step_number values where null
UPDATE product_eligibility_steps
SET sequence = step_number
WHERE sequence IS NULL;

UPDATE product_variant_steps
SET sequence = step_number
WHERE sequence IS NULL;

-- Enforce NOT NULL with minimum constraint semantics handled at application level
ALTER TABLE IF EXISTS product_eligibility_steps
    ALTER COLUMN sequence SET NOT NULL;

ALTER TABLE IF EXISTS product_variant_steps
    ALTER COLUMN sequence SET NOT NULL;


