-- Add activation columns per BaseActivationEntity
SET timezone = 'UTC';

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS "activatedDate" DATE;

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS "deactivatedDate" DATE;

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS active BOOLEAN; 