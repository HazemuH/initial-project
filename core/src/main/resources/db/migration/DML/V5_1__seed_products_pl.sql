-- V1_1 DML - Products (PL)

INSERT INTO products (id, name, code, description, category, is_active, configuration, created_by)
VALUES ('2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'Personal Loan', 'PL', 'Personal Loan product', 'LOAN', true, '{}', 'flyway')
ON CONFLICT (code) DO NOTHING;


