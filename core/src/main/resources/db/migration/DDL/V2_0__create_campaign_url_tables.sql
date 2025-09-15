-- V2_0 - Campaign URL Tables
SET timezone = 'UTC';

CREATE TABLE IF NOT EXISTS campaign_urls (
    id VARCHAR(64) PRIMARY KEY,
    product_category_id VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    utm_source VARCHAR(64) NOT NULL,
    utm_medium VARCHAR(64) NOT NULL,
    utm_campaign VARCHAR(128) NOT NULL,
    utm_content VARCHAR(128),
    utm_term VARCHAR(128),
    base_url VARCHAR(512) NOT NULL,
    generated_url VARCHAR(1024),
    start_date DATE,
    end_date DATE,
    total_conversion INTEGER DEFAULT 0,
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_campaign_product_category FOREIGN KEY (product_category_id) REFERENCES product_categories(id) ON DELETE CASCADE
);
