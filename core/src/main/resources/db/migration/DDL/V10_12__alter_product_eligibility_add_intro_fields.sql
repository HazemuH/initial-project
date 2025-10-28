-- V10_12 - Add intro/notice fields for eligibility intro section
SET timezone = 'UTC';

ALTER TABLE product_eligibility_configs
    ADD COLUMN IF NOT EXISTS intro_title VARCHAR(200),
    ADD COLUMN IF NOT EXISTS intro_description TEXT,
    ADD COLUMN IF NOT EXISTS notice_title VARCHAR(300);


