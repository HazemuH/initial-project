-- V7_2 - Seed additional master data (UTC)
SET timezone = 'UTC';

-- Postal coverage: use master_zips instead
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '12110', 'Kebayoran Baru', true, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


