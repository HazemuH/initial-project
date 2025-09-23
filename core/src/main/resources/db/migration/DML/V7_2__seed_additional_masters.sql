-- V7_2 - Seed additional master data (UTC)
SET timezone = 'UTC';

-- House Statuses
insert into master_house_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'OWN', 'Milik Sendiri', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_house_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'RENT', 'Sewa/Kontrak', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Customer Categories
insert into master_customer_categories(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'NEW', 'Nasabah Baru', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_customer_categories(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'EXIST', 'Nasabah Existing', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Credit Limit Bands
insert into master_credit_limit_bands(id, code, name, min_amount, max_amount, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CL_1', '≤ 10 Juta', 0, 10000000, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_credit_limit_bands(id, code, name, min_amount, max_amount, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CL_2', '10-20 Juta', 10000000, 20000000, 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Postal coverage: use master_zips instead
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '12110', 'Kebayoran Baru', true, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


