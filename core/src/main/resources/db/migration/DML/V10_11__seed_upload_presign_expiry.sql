-- Purpose: Seed presign expiry default for public file URLs
SET timezone = 'UTC';

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'upload.presign.expiry-seconds', 'NUMBER', '300', 'Presign URL expiry seconds for public files', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;


