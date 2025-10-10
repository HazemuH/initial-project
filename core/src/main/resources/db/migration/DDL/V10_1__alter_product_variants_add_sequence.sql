-- Purpose: Add sequence column to product_variants for deterministic ordering in public catalogs
-- Rationale: Frontend needs stable ordering; aligns with existing step sequencing
-- Author: flyway
-- Date: 2025-10-05

SET timezone = 'UTC';

-- 1) Add column (idempotent)
ALTER TABLE IF EXISTS product_variants
    ADD COLUMN IF NOT EXISTS sequence INTEGER;

-- 2) Backfill sequence per category if null, using alphabetical name order, starting from 0
WITH ord AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY product_category_id ORDER BY name ASC) - 1 AS seq
    FROM product_variants
)
UPDATE product_variants p
SET sequence = o.seq
FROM ord o
WHERE p.id = o.id AND p.sequence IS NULL;

-- 3) Constraints and defaults
ALTER TABLE IF EXISTS product_variants
    ALTER COLUMN sequence SET DEFAULT 0;

ALTER TABLE IF EXISTS product_variants
    ALTER COLUMN sequence SET NOT NULL;

-- 4) Index to support ordering per category
CREATE INDEX IF NOT EXISTS idx_variants_category_sequence
    ON product_variants (product_category_id, sequence);


