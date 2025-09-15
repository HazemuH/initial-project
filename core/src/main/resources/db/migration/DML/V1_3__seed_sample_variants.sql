-- V1_3 - Seed Sample Product Variants (Credit Card)
SET timezone = 'UTC';

WITH cc AS (
    SELECT id FROM product_categories WHERE code = 'CC'
)
INSERT INTO product_variants (id, product_category_id, code, name, status, is_active, created_by)
SELECT 'a1111111-1111-1111-1111-111111111111', cc.id, 'mySignature', 'mySignature Card', 'ACTIVE', TRUE, 'flyway' FROM cc
ON CONFLICT DO NOTHING;

WITH cc AS (
    SELECT id FROM product_categories WHERE code = 'CC'
)
INSERT INTO product_variants (id, product_category_id, code, name, status, is_active, created_by)
SELECT 'a2222222-2222-2222-2222-222222222222', cc.id, 'myPlatinum', 'myPlatinum Card', 'ACTIVE', TRUE, 'flyway' FROM cc
ON CONFLICT DO NOTHING;

WITH cc AS (
    SELECT id FROM product_categories WHERE code = 'CC'
)
INSERT INTO product_variants (id, product_category_id, code, name, status, is_active, created_by)
SELECT 'a3333333-3333-3333-3333-333333333333', cc.id, 'myGold', 'myGold Card', 'ACTIVE', TRUE, 'flyway' FROM cc
ON CONFLICT DO NOTHING;
