-- Insert default system roles
INSERT INTO roles (id, role_name, role_description, is_system_role, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'SUPER_ADMIN', 'Super Administrator with full system access', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ADMIN', 'System Administrator with administrative access', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_ADMIN', 'Security Administrator for security policies and RBAC', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_ADMIN', 'User Administrator for user management', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'AUDIT_ADMIN', 'Audit Administrator for audit logs and compliance', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'BIOMEDILAB_USER', 'BIOMEDILAB API user with limited access', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REPORT_USER', 'User with access to reports and analytics', true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'MONITORING', 'User with monitoring and health check access', true, true, 'SYSTEM')
ON CONFLICT (role_name) DO NOTHING;

-- Insert default permissions for different resource types
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by) VALUES
-- System Management Permissions
(gen_random_uuid()::VARCHAR(64), 'SYSTEM_VIEW', 'View system information', 'FUNCTION', NULL, NULL, 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SYSTEM_MANAGE', 'Manage system configuration', 'FUNCTION', NULL, NULL, 'MANAGE', true, 'SYSTEM'),

-- User Management Permissions
(gen_random_uuid()::VARCHAR(64), 'USER_VIEW', 'View user information', 'API', '/api/v1/admin/users/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_CREATE', 'Create new users', 'API', '/api/v1/admin/users/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_UPDATE', 'Update user information', 'API', '/api/v1/admin/users/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_DELETE', 'Delete users', 'API', '/api/v1/admin/users/**', 'DELETE', 'DELETE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_ACTIVATE', 'Activate user accounts', 'API', '/api/v1/admin/users/**/activate', 'POST', 'ACTIVATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_DEACTIVATE', 'Deactivate user accounts', 'API', '/api/v1/admin/users/**/deactivate', 'POST', 'DEACTIVATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'USER_UNLOCK', 'Unlock user accounts', 'API', '/api/v1/admin/users/**/unlock', 'POST', 'UNLOCK', true, 'SYSTEM'),

-- Security Policy Permissions
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_VIEW', 'View security policies', 'API', '/api/v1/admin/security-policies/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_CREATE', 'Create security policies', 'API', '/api/v1/admin/security-policies/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_UPDATE', 'Update security policies', 'API', '/api/v1/admin/security-policies/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_DELETE', 'Delete security policies', 'API', '/api/v1/admin/security-policies/**', 'DELETE', 'DELETE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_ACTIVATE', 'Activate security policies', 'API', '/api/v1/admin/security-policies/**/activate', 'POST', 'ACTIVATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'SECURITY_POLICY_DEACTIVATE', 'Deactivate security policies', 'API', '/api/v1/admin/security-policies/**/deactivate', 'POST', 'DEACTIVATE', true, 'SYSTEM'),

-- RBAC Management Permissions
(gen_random_uuid()::VARCHAR(64), 'ROLE_VIEW', 'View roles', 'API', '/api/v1/admin/roles/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_CREATE', 'Create roles', 'API', '/api/v1/admin/roles/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_UPDATE', 'Update roles', 'API', '/api/v1/admin/roles/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_DELETE', 'Delete roles', 'API', '/api/v1/admin/roles/**', 'DELETE', 'DELETE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'ROLE_ASSIGN', 'Assign roles to users', 'API', '/api/v1/admin/users/**/roles', 'POST', 'ASSIGN', true, 'SYSTEM'),

(gen_random_uuid()::VARCHAR(64), 'PERMISSION_VIEW', 'View permissions', 'API', '/api/v1/admin/permissions/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PERMISSION_CREATE', 'Create permissions', 'API', '/api/v1/admin/permissions/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PERMISSION_UPDATE', 'Update permissions', 'API', '/api/v1/admin/permissions/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PERMISSION_DELETE', 'Delete permissions', 'API', '/api/v1/admin/permissions/**', 'DELETE', 'DELETE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'PERMISSION_ASSIGN', 'Assign permissions to roles', 'API', '/api/v1/admin/roles/**/permissions', 'POST', 'ASSIGN', true, 'SYSTEM'),

-- Menu Management Permissions
(gen_random_uuid()::VARCHAR(64), 'MENU_VIEW', 'View menu structure', 'API', '/api/v1/admin/menus/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'MENU_CREATE', 'Create menu items', 'API', '/api/v1/admin/menus/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'MENU_UPDATE', 'Update menu items', 'API', '/api/v1/admin/menus/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'MENU_DELETE', 'Delete menu items', 'API', '/api/v1/admin/menus/**', 'DELETE', 'DELETE', true, 'SYSTEM'),

-- Audit and Monitoring Permissions
(gen_random_uuid()::VARCHAR(64), 'AUDIT_VIEW', 'View audit logs', 'API', '/api/v1/admin/audit/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'AUDIT_EXPORT', 'Export audit logs', 'API', '/api/v1/admin/audit/**/export', 'GET', 'EXPORT', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'MONITORING_VIEW', 'View system monitoring', 'API', '/actuator/**', 'GET', 'VIEW', true, 'SYSTEM'),

-- BIOMEDILAB API Permissions
(gen_random_uuid()::VARCHAR(64), 'BIOMEDILAB_API_VIEW', 'Access BIOMEDILAB API endpoints', 'API', '/api/v1/biomedilab/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'BIOMEDILAB_API_CREATE', 'Create via BIOMEDILAB API', 'API', '/api/v1/biomedilab/**', 'POST', 'CREATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'BIOMEDILAB_API_UPDATE', 'Update via BIOMEDILAB API', 'API', '/api/v1/BIOMEDILAB/**', 'PUT', 'UPDATE', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'BIOMEDILAB_API_DELETE', 'Delete via BIOMEDILAB API', 'API', '/api/v1/BIOMEDILAB/**', 'DELETE', 'DELETE', true, 'SYSTEM'),

-- Report Permissions
(gen_random_uuid()::VARCHAR(64), 'REPORT_VIEW', 'View reports', 'API', '/api/v1/reports/**', 'GET', 'VIEW', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REPORT_EXPORT', 'Export reports', 'API', '/api/v1/reports/**/export', 'GET', 'EXPORT', true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'REPORT_CREATE', 'Create reports', 'API', '/api/v1/reports/**', 'POST', 'CREATE', true, 'SYSTEM')
ON CONFLICT (permission_name) DO NOTHING;

-- Insert default menus
INSERT INTO menus (id, menu_name, menu_description, parent_menu_id, menu_path, menu_icon, menu_order, is_visible, is_active, created_by) VALUES
(gen_random_uuid()::VARCHAR(64), 'Dashboard', 'Main dashboard', NULL, '/dashboard', 'dashboard', 1, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'User Management', 'User management section', NULL, '/users', 'users', 2, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Security', 'Security management section', NULL, '/security', 'shield', 3, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'Reports', 'Reports and analytics', NULL, '/reports', 'chart', 4, true, true, 'SYSTEM'),
(gen_random_uuid()::VARCHAR(64), 'System', 'System administration', NULL, '/system', 'settings', 5, true, true, 'SYSTEM')
ON CONFLICT (menu_name) DO NOTHING; 