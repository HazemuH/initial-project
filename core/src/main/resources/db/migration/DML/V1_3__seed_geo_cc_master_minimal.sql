-- V6_6 - Seed minimal GEO and CC masters (UTC)
SET timezone = 'UTC';

-- GEO minimal
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK', 'DKI Jakarta', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1', 'Jakarta Selatan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_districts(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-1', 'Kebayoran Baru', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_villages(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-1-1', 'Selong', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '12110', 'Kebayoran Baru', true, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;