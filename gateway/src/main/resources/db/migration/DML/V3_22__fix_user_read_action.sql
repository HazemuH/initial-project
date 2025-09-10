-- Align action enum for USER_READ to existing enum values (use VIEW instead of READ)
UPDATE permissions
SET action = 'VIEW'
WHERE permission_name = 'USER_READ';


