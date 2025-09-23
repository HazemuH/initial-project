-- V6_4 - Seed minimal master data (UTC)
SET timezone = 'UTC';

-- Jobs
insert into master_jobs(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'EMP', 'Karyawan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_jobs(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ENT', 'Wiraswasta', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Industries
insert into master_industries(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'FIN', 'Keuangan/Perbankan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_industries(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'MNF', 'Manufaktur', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Employment Status
insert into master_employment_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'PERM', 'Tetap', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_employment_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CONT', 'Kontrak', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Job Titles
insert into master_job_titles(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'JR', 'Staf/Junior', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_job_titles(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SR', 'Senior/Supervisor', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Banks
insert into master_banks(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '097', 'Bank Mayapada', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Emergency Relations
insert into master_emergency_relations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SPOUSE', 'Suami/Istri', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_emergency_relations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'PARENT', 'Orang Tua', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Religions
insert into master_religions(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ISL', 'Islam', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_religions(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CHR', 'Kristen', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Marital Statuses
insert into master_marital_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SINGLE', 'Lajang', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_marital_statuses(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'MARRIED', 'Menikah', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Nationalities
insert into master_nationalities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'WNI', 'WNI', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_nationalities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'WNA', 'WNA', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Loan Purposes
insert into master_loan_purposes(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'EDU', 'Pendidikan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_loan_purposes(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'BUS', 'Modal Usaha', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Loan Tenors
insert into master_loan_tenors(id, code, name, months, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'TENOR_6', '6 Bulan', 6, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_loan_tenors(id, code, name, months, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'TENOR_12', '12 Bulan', 12, 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


