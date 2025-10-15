-- V3_37__seed_permissions_and_menus_combined.sql
-- Combined normalized MENU permissions + menus + menu_permissions (replacement for V3_30..V3_36)

-- Cleanup legacy (use temp table to reuse set across statements)
CREATE TEMP TABLE IF NOT EXISTS legacy_perms AS
SELECT id FROM permissions WHERE permission_name IN (
    'REFERRALS_VIEW','PRODUCTS_VIEW','PRODUCTS_UPDATE',
    'FILES_VIEW','FILES_CREATE',
    'CAMPAIGNS_VIEW',
    'USER_MGMT_VIEW','USER_MGMT_CREATE','USER_MGMT_UPDATE','USER_MGMT_DELETE',
    'ROLE_MANAGEMENT_VIEW','ROLE_MANAGEMENT_CREATE','ROLE_MANAGEMENT_UPDATE','ROLE_MANAGEMENT_DELETE','ROLE_MANAGEMENT_ASSIGN',
    'MASTER_VIEW','MASTER_UPDATE'
);

DELETE FROM menu_permissions WHERE permission_id IN (SELECT id FROM legacy_perms);
DELETE FROM role_permissions WHERE permission_id IN (SELECT id FROM legacy_perms);
DELETE FROM permissions WHERE id IN (SELECT id FROM legacy_perms);
DROP TABLE IF EXISTS legacy_perms;

-- Permissions (normalized)
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES (gen_random_uuid()::VARCHAR(64), 'DASHBOARD_VIEW', 'View dashboard', 'MENU', '/dashboard', NULL, 'VIEW', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'ROLE_VIEW', 'View roles', 'MENU', '/roles', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_CREATE', 'Create role', 'MENU', '/roles', NULL, 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_UPDATE', 'Update role', 'MENU', '/roles', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_DELETE', 'Delete role', 'MENU', '/roles', NULL, 'DELETE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_ASSIGN', 'Assign role to user', 'MENU', '/roles', NULL, 'ASSIGN', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES (gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_VIEW', 'View security policies', 'MENU', '/security-policies', NULL, 'VIEW', true, 'SYSTEM'),
       (gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_UPDATE', 'Update security policies', 'MENU', '/security-policies', NULL, 'UPDATE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'USER_VIEW', 'View users', 'MENU', '/users', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_CREATE', 'Create user', 'MENU', '/users', NULL, 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_UPDATE', 'Update user', 'MENU', '/users', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_DELETE', 'Delete user', 'MENU', '/users', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMS_VIEW', 'View system parameters', 'MENU', '/system-params', NULL, 'VIEW', true, 'SYSTEM'),
       (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMS_UPDATE', 'Update system parameters', 'MENU', '/system-params', NULL, 'UPDATE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Variants
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'VARIANT_VIEW', 'View product variants', 'MENU', '/variants', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'VARIANT_UPDATE', 'Update product variants', 'MENU', '/variants', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'VARIANT_DELETE', 'Delete product variants', 'MENU', '/variants', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Product CRUD
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'PRODUCT_VIEW', 'View products', 'MENU', '/products', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PRODUCT_CREATE', 'Create product', 'MENU', '/products', NULL, 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PRODUCT_UPDATE', 'Update product', 'MENU', '/products', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PRODUCT_DELETE', 'Delete product', 'MENU', '/products', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- File
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES (gen_random_uuid()::VARCHAR(64), 'FILE_VIEW', 'View files', 'MENU', '/files', NULL, 'VIEW', true, 'SYSTEM'),
       (gen_random_uuid()::VARCHAR(64), 'FILE_CREATE', 'Create/upload file', 'MENU', '/files', NULL, 'CREATE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Campaign CRUD
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_VIEW', 'View campaigns', 'MENU', '/campaigns', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_CREATE', 'Create campaign', 'MENU', '/campaigns', NULL, 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_UPDATE', 'Update campaign', 'MENU', '/campaigns', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_DELETE', 'Delete campaign', 'MENU', '/campaigns', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Referral CRUD
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'REFERRAL_VIEW', 'View referrals', 'MENU', '/referrals', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REFERRAL_CREATE', 'Create referral', 'MENU', '/referrals', NULL, 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REFERRAL_UPDATE', 'Update referral', 'MENU', '/referrals', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REFERRAL_DELETE', 'Delete referral', 'MENU', '/referrals', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Audit Logs
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES (gen_random_uuid()::VARCHAR(64), 'AUDIT_LOG_VIEW', 'View audit logs', 'MENU', '/audit/logs', NULL, 'VIEW', true, 'SYSTEM'),
       (gen_random_uuid()::VARCHAR(64), 'AUDIT_LOG_EXPORT', 'Export audit logs', 'MENU', '/audit/logs', NULL, 'EXPORT', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- PL
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'PL_NEED_CHECK_VIEW', 'PL Need Check list', 'MENU', '/pl/need-check', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_NEED_CHECK_UPDATE', 'PL Need Check update', 'MENU', '/pl/need-check', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_NEED_CHECK_APPROVE', 'PL Need Check approve', 'MENU', '/pl/need-check', NULL, 'APPROVE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_IN_REVIEW_VIEW', 'PL In Review list', 'MENU', '/pl/in-review', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_IN_REVIEW_UPDATE', 'PL In Review update', 'MENU', '/pl/in-review', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_READY_TO_SENT_VIEW', 'PL Ready To Sent', 'MENU', '/pl/ready-to-sent', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_APPROVED_VIEW', 'PL Approved', 'MENU', '/pl/approved', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL_REJECTED_VIEW', 'PL Rejected', 'MENU', '/pl/rejected', NULL, 'VIEW', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- CC
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'CC_NEED_CHECK_VIEW', 'CC Need Check list', 'MENU', '/cc/need-check', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_NEED_CHECK_UPDATE', 'CC Need Check update', 'MENU', '/cc/need-check', NULL, 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_NEED_CHECK_APPROVE', 'CC Need Check approve', 'MENU', '/cc/need-check', NULL, 'APPROVE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_NEED_CHECK_REJECT', 'CC Need Check reject', 'MENU', '/cc/need-check', NULL, 'REJECT', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_NEED_CHECK_REVIEW', 'CC Need Check review', 'MENU', '/cc/need-check', NULL, 'REVIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_IN_REVIEW_VIEW', 'CC In Review list', 'MENU', '/cc/in-review', NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_IN_REVIEW_APPROVE', 'CC In Review approve', 'MENU', '/cc/in-review', NULL, 'APPROVE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_IN_REVIEW_REJECT', 'CC In Review reject', 'MENU', '/cc/in-review', NULL, 'REJECT', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC_IN_REVIEW_REVIEW', 'CC In Review review', 'MENU', '/cc/in-review', NULL, 'REVIEW', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Menus (top-level + children as needed)
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'Dashboard', 'Main dashboard', NULL, '/dashboard', 'dashboard', 1, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Role Management', 'RBAC roles and permissions', NULL, '/roles', 'shield', 2, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Security Policies', 'Security policy settings', NULL, '/security-policies', 'lock', 3, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Users', 'User administration', NULL, '/users', 'users', 4, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PL', 'Personal Loan administration', NULL, '/pl', 'file-text', 5, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'CC', 'Credit Card administration', NULL, '/cc', 'credit-card', 6, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'System Parameters', 'System parameters', NULL, '/system-params', 'settings', 7, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Variants', 'Product variants', NULL, '/variants', 'layers', 8, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Products', 'Products', NULL, '/products', 'box', 9, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Files', 'File management', NULL, '/files', 'file', 10, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Campaigns', 'Campaign management', NULL, '/campaigns', 'megaphone', 11, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Referrals', 'Referrals', NULL, '/referrals', 'share', 12, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Audit Logs', 'Audit logs', NULL, '/audit/logs', 'list', 13, true, true, 'SYSTEM')
ON CONFLICT (menu_name) DO NOTHING;

WITH pl AS (SELECT id FROM menus WHERE menu_name = 'PL' LIMIT 1)
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by)
SELECT gen_random_uuid()::VARCHAR(64), 'PL Need Check', 'PL Need Check', pl.id, '/pl/need-check', 'check-square', 1, true, true, 'SYSTEM' FROM pl
ON CONFLICT (menu_name) DO NOTHING;

WITH pl2 AS (SELECT id FROM menus WHERE menu_name = 'PL' LIMIT 1)
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by)
SELECT gen_random_uuid()::VARCHAR(64), 'PL In Review', 'PL In Review', pl2.id, '/pl/in-review', 'eye', 2, true, true, 'SYSTEM' FROM pl2
ON CONFLICT (menu_name) DO NOTHING;

WITH cc AS (SELECT id FROM menus WHERE menu_name = 'CC' LIMIT 1)
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by)
SELECT gen_random_uuid()::VARCHAR(64), 'CC Need Check', 'CC Need Check', cc.id, '/cc/need-check', 'check-square', 1, true, true, 'SYSTEM' FROM cc
ON CONFLICT (menu_name) DO NOTHING;

-- Menu permissions mapping (subset shown; add others similarly if needed)
INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Dashboard' AND p.permission_name='DASHBOARD_VIEW'
ON CONFLICT (menu_id, permission_id) DO NOTHING;

INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Role Management' AND p.permission_name='ROLE_VIEW'
ON CONFLICT (menu_id, permission_id) DO NOTHING;
INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Role Management' AND p.permission_name='ROLE_CREATE'
ON CONFLICT (menu_id, permission_id) DO NOTHING;
INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Role Management' AND p.permission_name='ROLE_UPDATE'
ON CONFLICT (menu_id, permission_id) DO NOTHING;
INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Role Management' AND p.permission_name='ROLE_DELETE'
ON CONFLICT (menu_id, permission_id) DO NOTHING;
INSERT INTO menu_permissions (id, menu_id, permission_id, created_by)
SELECT gen_random_uuid()::VARCHAR(64), m.id, p.id, 'SYSTEM' FROM menus m JOIN permissions p ON m.menu_name='Role Management' AND p.permission_name='ROLE_ASSIGN'
ON CONFLICT (menu_id, permission_id) DO NOTHING;


