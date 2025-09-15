-- V2_1 - Indexes for Campaign URL
SET timezone = 'UTC';

CREATE INDEX IF NOT EXISTS idx_campaign_category_active ON campaign_urls(product_category_id, is_active);
CREATE INDEX IF NOT EXISTS idx_campaign_date_range ON campaign_urls(start_date, end_date);
CREATE INDEX IF NOT EXISTS idx_campaign_status ON campaign_urls(status);
