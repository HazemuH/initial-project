-- Seed default superadmin user using placeholders
-- Password should be a pre-bcrypted value provided via placeholders

SET timezone = 'UTC';

INSERT INTO superadmin_users (
    id, username, email, full_name, password_hash,
    password_changed_at, account_status, is_system_user, deletion_protected,
    created_by, updated_by
) VALUES (
    '${superadmin.id}',
    '${superadmin.username}',
    '${superadmin.email}',
    '${superadmin.full_name}',
    '${superadmin.password_hash}',
    CURRENT_TIMESTAMP AT TIME ZONE 'UTC',
    'ACTIVE',
    true,
    true,
    'SYSTEM',
    'SYSTEM'
) ON CONFLICT (username) DO NOTHING; 