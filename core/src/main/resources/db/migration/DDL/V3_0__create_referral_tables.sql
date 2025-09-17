-- V3_0 - Referral Tables
SET timezone = 'UTC';

CREATE TABLE IF NOT EXISTS referrals (
    id VARCHAR(64) PRIMARY KEY,
    product_category_id VARCHAR(64) NOT NULL,
    referral_name VARCHAR(128) NOT NULL,
    referral_code VARCHAR(64) NOT NULL,
    campaign_partner VARCHAR(128) NOT NULL,
    sales_id VARCHAR(64),
    pic_email VARCHAR(128),
    description TEXT,
    total_conversion INTEGER DEFAULT 0,
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_referral_category FOREIGN KEY (product_category_id) REFERENCES product_categories(id) ON DELETE CASCADE
);
