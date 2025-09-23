-- Seed minimal schema headers for PL and CC
insert into form_schemas(id, category_code, variant_code, version, config_version, active, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'PL', null, '1.0.0', 'pl-2025.09.18', true, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system')
on conflict do nothing;

insert into form_schemas(id, category_code, variant_code, version, config_version, active, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'CC', null, '1.0.0', 'cc-2025.09.18', true, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system')
on conflict do nothing;

-- Optionally seed a few steps for PL as starting point
with s as (
  select id from form_schemas where category_code='PL' and active=true limit 1
)
insert into form_steps(id, schema_id, key, title, step_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, s.id, v.key, v.title, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from s,
  (values ('DOMICILE','Domicile Coverage',0), ('DOCUMENTS','Upload Dokumen',1), ('PERSONAL','Data Pribadi',2), ('EMPLOYMENT','Pekerjaan & Penghasilan',3), ('LOAN','Fasilitas Pinjaman',4), ('DISBURSE','Data Pencairan',5), ('EMERGENCY','Kontak Darurat',6), ('CONSENT','Pernyataan & Persetujuan',7), ('REVIEW','Tinjau & Ajukan',8)) as v(key,title,ord)
on conflict do nothing;

-- Seed fields for PL (subset based on provided schema)
with sch as (
  select id as schema_id from form_schemas where category_code='PL' and active=true limit 1
), step as (
  select fs.id, fs.key, fs.schema_id from form_steps fs join sch on fs.schema_id=sch.schema_id
)
-- DOMICILE
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, admin_editable, revisable_by_customer, sensitive, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'domicile.postalCode', 'Kode Pos Domisili', 'TEXT', true, 10, false, true, false, 'TEXT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOMICILE'
on conflict do nothing;

insert into field_validations(id, field_id, regex, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, '^[0-9]{5}$', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_fields f join form_steps st on f.step_id=st.id and st.key='DOMICILE' and f.key='domicile.postalCode'
on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, admin_editable, revisable_by_customer, sensitive, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'domicile.covered', 'Area Tercover', 'BOOLEAN', false, 20, false, true, false, 'CHECKBOX', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOMICILE'
on conflict do nothing;

-- DOCUMENTS
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'identity.identityType', 'Jenis Identitas', 'RADIO', true, 10, 'RADIO', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

-- identity options
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('KTP','KTP',1),('KITAS','KITAS',2),('PASSPORT','Passport',3)) as v(val,lab,ord)
join form_fields f on f.key='identity.identityType';

-- File fields with constraints
-- ID_CARD_PHOTO
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.ID_CARD_PHOTO', 'Foto KTP/Passport/KITAS', 'FILE_REF', true, 20, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, min_width, min_height, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'ID_CARD_PHOTO', 5, 800, 800, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.ID_CARD_PHOTO' on conflict do nothing;

-- NPWP (optional)
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.NPWP', 'Foto NPWP (opsional)', 'FILE_REF', false, 30, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'NPWP', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.NPWP' on conflict do nothing;

-- SELFIE_WITH_ID
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.SELFIE_WITH_ID', 'Foto Selfie dengan Identitas', 'FILE_REF', true, 40, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, min_width, min_height, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'SELFIE_WITH_ID', 5, 800, 800, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.SELFIE_WITH_ID' on conflict do nothing;

-- PAYSLIP (optional)
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.PAYSLIP', 'Slip Gaji/Kartu Kredit Bank Lain (opsional)', 'FILE_REF', false, 50, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'PAYSLIP', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.PAYSLIP' on conflict do nothing;

-- BANK_STATEMENT
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.BANK_STATEMENT', 'Halaman Depan Buku Tabungan/M-Banking', 'FILE_REF', true, 60, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'BANK_STATEMENT', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.BANK_STATEMENT' on conflict do nothing;

-- SIGNATURE
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'documents.SIGNATURE', 'Foto Tanda Tangan', 'FILE_REF', true, 70, 'FILE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DOCUMENTS' on conflict do nothing;

insert into field_file_constraints(id, field_id, doc_type, max_size_mb, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'SIGNATURE', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='documents.SIGNATURE' on conflict do nothing;

-- PERSONAL basic fields (subset)
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.fullName', 'Nama Lengkap', 'TEXT', true, 10, 'TEXT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

insert into field_validations(id, field_id, max_length, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 100, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='personal.fullName' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.email', 'Alamat Email', 'EMAIL', true, 20, 'EMAIL', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.mobile', 'No. Ponsel', 'PHONE', true, 30, 'PHONE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

insert into field_validations(id, field_id, regex, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, '^\\+?62[0-9]{8,15}$', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='personal.mobile' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.birthPlace', 'Tempat Lahir', 'TEXT', true, 40, 'TEXT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.dob', 'Tanggal Lahir', 'DATE', true, 50, 'DATEPICKER', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

-- Gender
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.gender', 'Jenis Kelamin', 'RADIO', true, 60, 'RADIO', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('M','Laki-laki',1),('F','Perempuan',2)) as v(val,lab,ord)
join form_fields f on f.key='personal.gender';

-- Religion
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.religion', 'Agama', 'SELECT', true, 70, 'SELECT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('Islam','Islam',1),('Kristen','Kristen',2),('Katolik','Katolik',3),('Hindu','Hindu',4),('Buddha','Buddha',5),('Konghucu','Konghucu',6),('Lainnya','Lainnya',7)) as v(val,lab,ord)
join form_fields f on f.key='personal.religion';

-- Nationality
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.nationality', 'Kewarganegaraan', 'RADIO', true, 80, 'RADIO', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('WNI','WNI',1),('WNA','WNA',2)) as v(val,lab,ord)
join form_fields f on f.key='personal.nationality';

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.motherMaidenName', 'Nama Gadis Ibu Kandung', 'TEXT', true, 90, 'TEXT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.maritalStatus', 'Status Perkawinan', 'SELECT', true, 100, 'SELECT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('SINGLE','Lajang',1),('MARRIED','Menikah',2),('DIVORCED','Cerai',3)) as v(val,lab,ord)
join form_fields f on f.key='personal.maritalStatus';

-- Spouse name visible only if married
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.spouseName', 'Nama Pasangan', 'TEXT', false, 110, 'TEXT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_visibility_rules(id, field_id, when_field, op, value, logic, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'personal.maritalStatus', '=', 'MARRIED', 'AND', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='personal.spouseName' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'personal.dependents', 'Jumlah Tanggungan', 'NUMBER', true, 120, 'NUMBER', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_validations(id, field_id, min_numeric, max_numeric, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 0, 15, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='personal.dependents' on conflict do nothing;

-- sameAsId toggle and some address fields (subset)
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, default_value, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'address.sameAsId', 'Alamat domisili sama dengan KTP?', 'BOOLEAN', true, 130, 'CHECKBOX', 'false', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='PERSONAL' on conflict do nothing;

-- id address line
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'address.id.addressLine', 'Alamat sesuai KTP - Alamat', 'TEXTAREA', true, 140, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='PERSONAL' on conflict do nothing;

-- id postal with regex
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'address.id.postalCode', 'Kode Pos', 'TEXT', true, 148, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_validations(id, field_id, regex, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, '^[0-9]{5}$', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='address.id.postalCode' on conflict do nothing;

-- dom address line (visible when sameAsId=false)
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'address.dom.addressLine', 'Alamat Domisili - Alamat', 'TEXTAREA', true, 150, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='PERSONAL' on conflict do nothing;
insert into field_visibility_rules(id, field_id, when_field, op, value, logic, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 'address.sameAsId', '=', 'false', 'AND', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='address.dom.addressLine' on conflict do nothing;

-- EMPLOYMENT minimal
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'employment.job', 'Pekerjaan', 'SELECT', true, 10, 'AUTOCOMPLETE', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='EMPLOYMENT' on conflict do nothing;
insert into field_option_providers(id, field_id, url, query_param, min_chars, debounce_ms, cache_ttl_sec, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, '/api/v1/public/pl/masters?key=jobs', 'q', 1, 250, 300, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='employment.job' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'employment.lengthOfWorkMonths', 'Lama Bekerja (bulan)', 'NUMBER', true, 80, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='EMPLOYMENT' on conflict do nothing;
insert into field_validations(id, field_id, min_numeric, max_numeric, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 0, 600, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='employment.lengthOfWorkMonths' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'employment.grossMonthlyIncome', 'Penghasilan Kotor per Bulan', 'CURRENCY', true, 100, 'CURRENCY', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='EMPLOYMENT' on conflict do nothing;
insert into field_validations(id, field_id, min_numeric, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 1000000, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='employment.grossMonthlyIncome' on conflict do nothing;

-- LOAN subset
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'loan.amount', 'Jumlah Pinjaman', 'CURRENCY', true, 10, 'CURRENCY', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='LOAN' on conflict do nothing;
insert into field_validations(id, field_id, min_numeric, max_numeric, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 5000000, 200000000, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='loan.amount' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'loan.tenor', 'Jangka Waktu', 'SELECT', true, 20, 'SELECT', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='LOAN' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val::text, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values (6,'6 Bulan',1),(12,'12 Bulan',2),(24,'24 Bulan',3),(36,'36 Bulan',4),(48,'48 Bulan',5)) as v(val,lab,ord)
join form_fields f on f.key='loan.tenor';

-- DISBURSE subset
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'disbursement.accountNumber', 'Nomor Rekening Pemohon', 'TEXT', true, 20, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='DISBURSE' on conflict do nothing;
insert into field_validations(id, field_id, min_length, max_length, regex, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, 8, 20, '^[0-9]+$', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_fields f where f.key='disbursement.accountNumber' on conflict do nothing;

-- EMERGENCY subset
insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'emergency.fullName', 'Nama Lengkap Kontak Darurat', 'TEXT', true, 10, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system'
from form_steps st where st.key='EMERGENCY' on conflict do nothing;

insert into form_fields(id, schema_id, step_id, key, label, type, required, field_order, widget, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, st.schema_id, st.id, 'emergency.gender', 'Jenis Kelamin', 'RADIO', true, 40, 'RADIO', (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from form_steps st where st.key='EMERGENCY' on conflict do nothing;
insert into field_options(id, field_id, value, label, option_order, created_at, created_by, updated_at, updated_by)
select gen_random_uuid()::text, f.id, v.val, v.lab, v.ord, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system' from (values ('M','Laki-laki',1),('F','Perempuan',2)) as v(val,lab,ord)
join form_fields f on f.key='emergency.gender';


