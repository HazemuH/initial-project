-- V3_1 - Referral Indexes & Constraints
SET timezone = 'UTC';

CREATE UNIQUE INDEX IF NOT EXISTS uq_referral_code ON referrals(referral_code);
CREATE INDEX IF NOT EXISTS idx_referral_category_active ON referrals(product_category_id, is_active);
CREATE INDEX IF NOT EXISTS idx_referral_status ON referrals(status);
