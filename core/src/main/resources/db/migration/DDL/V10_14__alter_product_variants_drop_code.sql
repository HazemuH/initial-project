-- V10_14 - Drop unique index on (product_category_id, code) for product_variants
SET timezone = 'UTC';

-- Drop unique index if exists (name created by V1_1)
DROP INDEX IF EXISTS uq_variant_category_code;


