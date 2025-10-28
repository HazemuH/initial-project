-- V10_15 - Drop column code from product_variants (post index drop)
SET timezone = 'UTC';

ALTER TABLE IF EXISTS product_variants
    DROP COLUMN IF EXISTS code;


