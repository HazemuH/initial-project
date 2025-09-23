-- V7_1 - Align credit limit bands structure (UTC)
-- Rationale: ensure min_amount and max_amount exist to match CC requirements and existing seeds
SET timezone = 'UTC';

ALTER TABLE IF EXISTS master_credit_limit_bands
    ADD COLUMN IF NOT EXISTS min_amount NUMERIC(18,2),
    ADD COLUMN IF NOT EXISTS max_amount NUMERIC(18,2);


