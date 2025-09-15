-- V1_1 - Indexes & Constraints for Product Core
SET timezone = 'UTC';

-- product_eligibility_steps: unique(step per config)
CREATE UNIQUE INDEX IF NOT EXISTS uq_eligibility_steps_config_number
    ON product_eligibility_steps (config_id, step_number);

-- product_variants: unique(code per category)
CREATE UNIQUE INDEX IF NOT EXISTS uq_variant_category_code
    ON product_variants (product_category_id, code);

-- product_variant_steps: unique(step per variant)
CREATE UNIQUE INDEX IF NOT EXISTS uq_variant_steps_variant_number
    ON product_variant_steps (variant_id, step_number);

-- lookups
CREATE INDEX IF NOT EXISTS idx_product_categories_active ON product_categories(is_active);
CREATE INDEX IF NOT EXISTS idx_variants_category_active ON product_variants(product_category_id, is_active);
CREATE INDEX IF NOT EXISTS idx_eligibility_config_category ON product_eligibility_configs(product_category_id);
