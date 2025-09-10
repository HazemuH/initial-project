-- Ensure USER_READ permission exists to match @PreAuthorize('hasPermission("USER","READ")')
INSERT INTO permissions (id, permission_name, permission_description, resource_type, resource_path, http_method, action, is_active, created_by)
SELECT gen_random_uuid()::VARCHAR(64), 'USER_READ', 'Read current user profile', 'API', '/api/v1/users/me', 'GET', 'READ', true, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE permission_name = 'USER_READ');

-- Assign USER domain permissions to USER_ADMIN role
-- This covers READ/VIEW/CREATE/UPDATE/DELETE/ACTIVATE/DEACTIVATE/UNLOCK
WITH role_cte AS (
  SELECT id FROM roles WHERE role_name = 'USER_ADMIN' AND is_active = true LIMIT 1
), perm_cte AS (
  SELECT id FROM permissions WHERE permission_name IN (
    'USER_READ','USER_VIEW','USER_CREATE','USER_UPDATE','USER_DELETE','USER_ACTIVATE','USER_DEACTIVATE','USER_UNLOCK'
  ) AND is_active = true
)
INSERT INTO role_permissions (id, role_id, permission_id, is_active, created_by)
SELECT gen_random_uuid()::VARCHAR(64), (SELECT id FROM role_cte), p.id, true, 'SYSTEM'
FROM perm_cte p
WHERE (SELECT id FROM role_cte) IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM role_permissions rp WHERE rp.role_id = (SELECT id FROM role_cte) AND rp.permission_id = p.id
  );


