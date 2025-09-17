-- V1_2 - Seed Product Categories (PL, CC)
SET timezone = 'UTC';

INSERT INTO product_categories (id, code, name, is_active, created_by)
VALUES
    ('2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'PL', 'Personal Loan', TRUE, 'flyway')
ON CONFLICT (code) DO NOTHING;

INSERT INTO product_categories (id, code, name, is_active, created_by)
VALUES
    ('5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'CC', 'Credit Card', TRUE, 'flyway')
ON CONFLICT (code) DO NOTHING;
