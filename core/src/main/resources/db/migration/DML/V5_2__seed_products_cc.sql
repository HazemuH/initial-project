-- V1_2 DML - Products (CC)

INSERT INTO products (id, name, code, description, category, is_active, configuration, created_by)
VALUES ('5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'Credit Card', 'CC', 'Credit Card product', 'CARD', true, '{}', 'flyway')
ON CONFLICT (code) DO NOTHING;


