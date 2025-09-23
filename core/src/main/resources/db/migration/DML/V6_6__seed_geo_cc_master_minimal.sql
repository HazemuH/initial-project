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

insert into master_income_bands(id, code, name, min_amount, max_amount, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'INC_1', '≤ 5 Juta', 0, 5000000, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- CC minimal
insert into master_card_catalog(id, code, name, benefits_html, fees_html, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'MYGOLD', 'myGold', '<ul><li>Benefit A</li></ul>', '<p>Biaya tahunan Rp X</p>', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_credit_limit_bands(id, code, name, min_amount, max_amount, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CL_1', '5-10 Juta', 5000000, 10000000, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_auto_payment_options(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'NONE', 'None', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_auto_payment_options(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'MIN', 'Minimum', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_auto_payment_options(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'FULL', 'Full', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_insurance_options(id, code, name, description, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'INS_A', 'Asuransi A', 'Deskripsi singkat', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

insert into master_customer_categories(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'NEW', 'Nasabah Baru', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


