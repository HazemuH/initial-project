-- Drop password column from users; LDAP is source of truth for regular users
ALTER TABLE users
    DROP COLUMN IF EXISTS password;


