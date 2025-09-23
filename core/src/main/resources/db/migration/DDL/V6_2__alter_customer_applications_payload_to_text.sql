-- Align existing databases where payload_json was created as jsonb in earlier runs
alter table if exists customer_applications
    alter column payload_json type text using payload_json::text;


