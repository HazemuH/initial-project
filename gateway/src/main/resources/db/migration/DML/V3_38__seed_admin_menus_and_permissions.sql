-- V3_38__seed_admin_menus_and_permissions.sql
-- Purpose: Normalize and align MENU permissions, menus, and default role permissions
-- Notes:
-- - Uses permission_name in the form RESOURCE_ACTION to align with @PreAuthorize("hasPermission('RESOURCE','ACTION')")
-- - For view/list endpoints, we standardize DB action as VIEW (controllers may use READ; evaluator maps READ->VIEW)
-- - For application decision endpoints, we persist permission_name `*_DECIDE` but store action as MANAGE
--   to stay within the Permission.Action enum while matching controller checks and JWT authorities

SET timezone = 'UTC';

-- ===== Cleanup existing data (make migration idempotent and deterministic) =====
-- Remove all MENU-type permissions (cascades to role_permissions and menu_permissions)
DELETE FROM permissions WHERE resource_type = 'MENU';

-- Remove menus for the admin console items we manage (by path to cover legacy names)
DELETE FROM menus WHERE menu_path IN (
    '/applications/pl',
    '/applications/cc',
    '/roles',
    '/users',
    '/whistle',
    '/referrals',
    '/campaigns',
    '/products',
    '/system-params',
    '/master-data',
    '/audit/logs'
);

-- ===== Permissions (MENU type) =====
-- Core menus: PL/CC Applications, Roles, Users, Whistle, Referral, Campaign, Product, System Param, Masters, Audit
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
VALUES
    -- Applications (PL)
    (gen_random_uuid()::VARCHAR(64), 'PL_APPLICATION_VIEW', 'View Personal Loan applications', 'MENU', '/applications/pl', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'PL_APPLICATION_UPDATE', 'Update PL application payload/notes', 'MENU', '/applications/pl', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'PL_APPLICATION_DECIDE', 'Approve/Reject PL applications', 'MENU', '/applications/pl', NULL, 'MANAGE', true, 'SYSTEM'),

    -- Applications (CC)
    (gen_random_uuid()::VARCHAR(64), 'CC_APPLICATION_VIEW', 'View Credit Card applications', 'MENU', '/applications/cc', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'CC_APPLICATION_UPDATE', 'Update CC application payload/notes', 'MENU', '/applications/cc', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'CC_APPLICATION_DECIDE', 'Approve/Reject CC applications', 'MENU', '/applications/cc', NULL, 'MANAGE', true, 'SYSTEM'),

    -- Roles & Permissions
    (gen_random_uuid()::VARCHAR(64), 'ROLE_VIEW', 'View roles', 'MENU', '/roles', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'ROLE_CREATE', 'Create role', 'MENU', '/roles', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'ROLE_UPDATE', 'Update role', 'MENU', '/roles', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'ROLE_DELETE', 'Delete role', 'MENU', '/roles', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'ROLE_ASSIGN', 'Assign role to user', 'MENU', '/roles', NULL, 'ASSIGN', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'PERMISSION_VIEW', 'View permissions', 'MENU', '/roles', NULL, 'VIEW', true, 'SYSTEM'),

    -- User Management
    (gen_random_uuid()::VARCHAR(64), 'USER_VIEW', 'View users', 'MENU', '/users', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'USER_CREATE', 'Create user', 'MENU', '/users', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'USER_UPDATE', 'Update user', 'MENU', '/users', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'USER_DELETE', 'Delete user', 'MENU', '/users', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'USER_ACTIVATE', 'Activate user', 'MENU', '/users', NULL, 'ACTIVATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'USER_DEACTIVATE', 'Deactivate user', 'MENU', '/users', NULL, 'DEACTIVATE', true, 'SYSTEM'),

    -- Whistleblowing
    (gen_random_uuid()::VARCHAR(64), 'WHISTLE_VIEW', 'View whistleblowing reports', 'MENU', '/whistle', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'WHISTLE_UPDATE', 'Process whistleblowing reports', 'MENU', '/whistle', NULL, 'UPDATE', true, 'SYSTEM'),

    -- Referral
    (gen_random_uuid()::VARCHAR(64), 'REFERRAL_VIEW', 'View referral codes', 'MENU', '/referrals', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'REFERRAL_CREATE', 'Create referral code', 'MENU', '/referrals', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'REFERRAL_UPDATE', 'Update referral code', 'MENU', '/referrals', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'REFERRAL_DELETE', 'Delete referral code', 'MENU', '/referrals', NULL, 'DELETE', true, 'SYSTEM'),

    -- Campaign URL
    (gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_VIEW', 'View campaign URLs', 'MENU', '/campaigns', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_CREATE', 'Create campaign URL', 'MENU', '/campaigns', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_UPDATE', 'Update campaign URL', 'MENU', '/campaigns', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'CAMPAIGN_DELETE', 'Delete campaign URL', 'MENU', '/campaigns', NULL, 'DELETE', true, 'SYSTEM'),

    -- Product Configuration
    (gen_random_uuid()::VARCHAR(64), 'PRODUCT_VIEW', 'View products/configuration', 'MENU', '/products', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'PRODUCT_UPDATE', 'Update products/configuration', 'MENU', '/products', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'PRODUCT_DELETE', 'Delete product items', 'MENU', '/products', NULL, 'DELETE', true, 'SYSTEM'),

    -- System Parameter
    (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMETER_VIEW', 'View system parameters', 'MENU', '/system-params', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMETER_CREATE', 'Create system parameter', 'MENU', '/system-params', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMETER_UPDATE', 'Update system parameter', 'MENU', '/system-params', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'SYSTEM_PARAMETER_DELETE', 'Delete system parameter', 'MENU', '/system-params', NULL, 'DELETE', true, 'SYSTEM'),

    -- Master Data (synthetic parent menu + common masters)
    (gen_random_uuid()::VARCHAR(64), 'MASTER_DATA_VIEW', 'Access Master Data section', 'MENU', '/master-data', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_BANK_VIEW', 'View master banks', 'MENU', '/master-data/banks', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_BANK_CREATE', 'Create master bank', 'MENU', '/master-data/banks', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_BANK_UPDATE', 'Update master bank', 'MENU', '/master-data/banks', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_BANK_DELETE', 'Delete master bank', 'MENU', '/master-data/banks', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_VIEW', 'View master jobs', 'MENU', '/master-data/jobs', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_CREATE', 'Create master job', 'MENU', '/master-data/jobs', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_UPDATE', 'Update master job', 'MENU', '/master-data/jobs', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_DELETE', 'Delete master job', 'MENU', '/master-data/jobs', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_TITLE_VIEW', 'View master job titles', 'MENU', '/master-data/job-titles', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_TITLE_CREATE', 'Create master job title', 'MENU', '/master-data/job-titles', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_TITLE_UPDATE', 'Update master job title', 'MENU', '/master-data/job-titles', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_JOB_TITLE_DELETE', 'Delete master job title', 'MENU', '/master-data/job-titles', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_CREDIT_LIMIT_BAND_VIEW', 'View credit limit bands', 'MENU', '/master-data/credit-limit-bands', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_CREDIT_LIMIT_BAND_CREATE', 'Create credit limit band', 'MENU', '/master-data/credit-limit-bands', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_CREDIT_LIMIT_BAND_UPDATE', 'Update credit limit band', 'MENU', '/master-data/credit-limit-bands', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_CREDIT_LIMIT_BAND_DELETE', 'Delete credit limit band', 'MENU', '/master-data/credit-limit-bands', NULL, 'DELETE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_AUTODEBIT_MODE_VIEW', 'View autodebit modes', 'MENU', '/master-data/autodebit-modes', NULL, 'VIEW', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_AUTODEBIT_MODE_CREATE', 'Create autodebit mode', 'MENU', '/master-data/autodebit-modes', NULL, 'CREATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_AUTODEBIT_MODE_UPDATE', 'Update autodebit mode', 'MENU', '/master-data/autodebit-modes', NULL, 'UPDATE', true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'MASTER_AUTODEBIT_MODE_DELETE', 'Delete autodebit mode', 'MENU', '/master-data/autodebit-modes', NULL, 'DELETE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- ===== Menus (upsert by unique menu_name) =====
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by)
VALUES
    (gen_random_uuid()::VARCHAR(64), 'Personal Loan Applications', 'Administer Personal Loan applications', NULL, '/applications/pl', 'file-text', 1, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Credit Card Applications', 'Administer Credit Card applications', NULL, '/applications/cc', 'credit-card', 2, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Roles Management', 'RBAC roles and permissions', NULL, '/roles', 'shield', 3, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'User Management', 'Manage users', NULL, '/users', 'users', 4, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Whistleblowing', 'Whistleblowing management', NULL, '/whistle', 'flag', 5, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Referral Code', 'Referral codes management', NULL, '/referrals', 'share', 6, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Campaign URL Form', 'Campaign URL management', NULL, '/campaigns', 'megaphone', 7, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Product Configuration', 'Product configuration', NULL, '/products', 'box', 8, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'System Parameter', 'Runtime system parameters', NULL, '/system-params', 'settings', 9, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Master Data', 'Master datasets', NULL, '/master-data', 'database', 10, true, true, 'SYSTEM'),
    (gen_random_uuid()::VARCHAR(64), 'Log Activity', 'Audit logs', NULL, '/audit/logs', 'list', 11, true, true, 'SYSTEM')
ON CONFLICT (menu_name) DO UPDATE SET
    menu_path = EXCLUDED.menu_path,
    menu_icon = EXCLUDED.menu_icon,
    menu_order = EXCLUDED.menu_order,
    is_visible = EXCLUDED.is_visible,
    is_active = EXCLUDED.is_active,
    updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC',
    updated_by = 'SYSTEM';

-- ===== Menu-Permissions (link menu to its VIEW permission) =====
-- Helper to link a menu to a permission by their names
DO $$
DECLARE
    m RECORD;
    p_name TEXT;
BEGIN
    FOR m IN SELECT menu_name FROM menus WHERE menu_name IN (
        'Personal Loan Applications','Credit Card Applications','Roles Management','User Management',
        'Whistleblowing','Referral Code','Campaign URL Form','Product Configuration','System Parameter','Master Data','Log Activity'
    ) LOOP
        p_name := CASE m.menu_name
            WHEN 'Personal Loan Applications' THEN 'PL_APPLICATION_VIEW'
            WHEN 'Credit Card Applications' THEN 'CC_APPLICATION_VIEW'
            WHEN 'Roles Management' THEN 'ROLE_VIEW'
            WHEN 'User Management' THEN 'USER_VIEW'
            WHEN 'Whistleblowing' THEN 'WHISTLE_VIEW'
            WHEN 'Referral Code' THEN 'REFERRAL_VIEW'
            WHEN 'Campaign URL Form' THEN 'CAMPAIGN_VIEW'
            WHEN 'Product Configuration' THEN 'PRODUCT_VIEW'
            WHEN 'System Parameter' THEN 'SYSTEM_PARAMETER_VIEW'
            WHEN 'Master Data' THEN 'MASTER_DATA_VIEW'
            WHEN 'Log Activity' THEN 'AUDIT_VIEW'
        END;

        IF p_name IS NOT NULL THEN
            INSERT INTO menu_permissions (id, menu_id, permission_id, is_required, access_level, description, created_by)
            SELECT gen_random_uuid()::VARCHAR(64), m2.id, p.id, true, 'VIEW', 'Required to view menu', 'SYSTEM'
            FROM menus m2, permissions p
            WHERE m2.menu_name = m.menu_name AND p.permission_name = p_name
            ON CONFLICT (menu_id, permission_id) DO NOTHING;
        END IF;
    END LOOP;
END$$;

-- ===== Default role assignments =====
-- ADMIN: get broad admin permissions for all menus
DO $$
DECLARE
    admin_id VARCHAR(64);
BEGIN
    SELECT id INTO admin_id FROM roles WHERE role_name = 'ADMIN';
    IF admin_id IS NOT NULL THEN
        INSERT INTO role_permissions (id, role_id, permission_id, created_by)
        SELECT gen_random_uuid()::VARCHAR(64), admin_id, p.id, 'SYSTEM'
        FROM permissions p
        WHERE p.resource_type = 'MENU'
        ON CONFLICT (role_id, permission_id) DO NOTHING;
    END IF;
END$$;

-- USER_ADMIN: user management + read roles/permissions
DO $$
DECLARE
    r_id VARCHAR(64);
BEGIN
    SELECT id INTO r_id FROM roles WHERE role_name = 'USER_ADMIN';
    IF r_id IS NOT NULL THEN
        INSERT INTO role_permissions (id, role_id, permission_id, created_by)
        SELECT gen_random_uuid()::VARCHAR(64), r_id, p.id, 'SYSTEM'
        FROM permissions p
        WHERE p.permission_name IN (
            'USER_VIEW','USER_CREATE','USER_UPDATE','USER_DELETE','USER_ACTIVATE','USER_DEACTIVATE',
            'ROLE_VIEW','ROLE_ASSIGN','PERMISSION_VIEW'
        )
        ON CONFLICT (role_id, permission_id) DO NOTHING;
    END IF;
END$$;

-- AUDIT_ADMIN: audit logs view
DO $$
DECLARE
    r_id VARCHAR(64);
BEGIN
    SELECT id INTO r_id FROM roles WHERE role_name = 'AUDIT_ADMIN';
    IF r_id IS NOT NULL THEN
        INSERT INTO role_permissions (id, role_id, permission_id, created_by)
        SELECT gen_random_uuid()::VARCHAR(64), r_id, p.id, 'SYSTEM'
        FROM permissions p
        WHERE p.permission_name IN ('AUDIT_VIEW')
        ON CONFLICT (role_id, permission_id) DO NOTHING;
    END IF;
END$$;


