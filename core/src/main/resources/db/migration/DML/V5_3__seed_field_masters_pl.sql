-- V1_3 DML - Field Masters (PL)

INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
-- Step 0: Screening (per PRD)
('11112222-3333-4444-5555-666677778801', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'domicile_postal_code', 'TEXT', 'screening', 'Current domicile postal code',
 true, 0, 1, 'screening', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]{5}$"},"display":{"label":"Kode Pos"}}', 'system'),
('11112222-3333-4444-5555-666677778802', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'has_mayapada_account', 'SELECT', 'screening', 'Has Bank Mayapada account',
 true, 0, 2, 'screening', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Ya"},{"value":"NO","label":"Tidak"}]},"validation":{"required":true},"display":{"label":"Punya Rekening Mayapada?"}}', 'system'),
('11112222-3333-4444-5555-666677778803', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'preferred_branch', 'DROPDOWN', 'screening', 'Nearest/preferred branch',
 false, 0, 3, 'screening', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"searchable":true},"display":{"label":"Cabang Terdekat"}}', 'system'),
('11112222-3333-4444-5555-666677778804', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'id_type', 'SELECT', 'documents', 'ID Type selection',
 true, 0, 4, 'screening', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"KTP","label":"KTP"},{"value":"PASSPORT","label":"Passport"},{"value":"KITAS","label":"KITAS"}]},"validation":{"required":true},"display":{"label":"Jenis Identitas"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334401', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'full_name', 'TEXT', 'personal', 'Full name as per ID card',
 true, 1, 1, 'personal_info', true, 1, 1, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"placeholder":"Enter your full name","maxLength":255},"validation":{"required":true,"minLength":3},"display":{"label":"Full Name"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334402', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'ktp_number', 'TEXT', 'personal', 'KTP/ID card number',
 true, 1, 2, 'personal_info', true, 1, 2, 'verification', true,
 false, true, true, 'CONFIDENTIAL', '{"input":{"maxLength":16,"pattern":"^[0-9]{16}$"},"validation":{"required":true,"pattern":"^[0-9]{16}$"},"display":{"label":"KTP Number"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334403', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'email', 'EMAIL', 'personal', 'Email address',
 true, 1, 3, 'personal_info', true, 1, 3, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"email":true},"display":{"label":"Email Address"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334404', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'phone_number', 'PHONE', 'personal', 'Mobile phone number',
 true, 1, 4, 'personal_info', true, 1, 4, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^08[0-9]{8,11}$"},"display":{"label":"Phone Number"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334405', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'birth_date', 'DATE', 'personal', 'Date of birth',
 true, 1, 5, 'personal_info', true, 1, 5, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"type":"date"},"validation":{"required":true,"maxAge":65,"minAge":21},"display":{"label":"Date of Birth"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334406', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'employment_type', 'DROPDOWN', 'employment', 'Type of employment',
 true, 2, 1, 'employment_info', true, 2, 1, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"searchable":true},"validation":{"required":true},"display":{"label":"Employment Type"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334407', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_name', 'TEXT', 'employment', 'Company name',
 true, 2, 2, 'employment_info', true, 2, 2, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true},"display":{"label":"Company Name"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334408', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'monthly_income', 'CURRENCY', 'employment', 'Monthly gross income',
 true, 2, 3, 'employment_info', true, 2, 3, 'financial_review', true,
 false, true, true, 'CONFIDENTIAL', '{"input":{"prefix":"Rp","format":"currency"},"validation":{"required":true,"min":3000000},"display":{"label":"Monthly Income"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-001122334409', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'loan_amount', 'CURRENCY', 'loan', 'Requested loan amount',
 true, 3, 1, 'loan_info', true, 3, 1, 'loan_review', true,
 true, false, false, 'INTERNAL', '{"input":{"prefix":"Rp","format":"currency"},"validation":{"required":true,"min":5000000,"max":500000000},"display":{"label":"Loan Amount"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440a', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'loan_purpose', 'DROPDOWN', 'loan', 'Purpose of loan',
 true, 3, 2, 'loan_info', true, 3, 2, 'loan_review', true,
 false, true, false, 'INTERNAL', '{"input":{"searchable":true},"validation":{"required":true},"display":{"label":"Loan Purpose"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440b', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'loan_term', 'SELECT', 'loan', 'Loan term in months',
 true, 3, 3, 'loan_info', true, 3, 3, 'loan_review', true,
 true, false, false, 'INTERNAL', '{"input":{"options":[{"value":12,"label":"12 months"},{"value":24,"label":"24 months"},{"value":36,"label":"36 months"}]},"validation":{"required":true},"display":{"label":"Loan Term"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440c', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'ktp_photo', 'FILE', 'documents', 'KTP photo/scan',
 true, 4, 1, 'documents', true, 4, 1, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":5,"max_files":1},"validation":{"required":true},"display":{"label":"KTP Photo"}}', 'system'),
('22223333-4444-5555-6666-777788889901', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'npwp_photo', 'FILE', 'documents', 'NPWP photo (optional)',
 false, 4, 2, 'documents', true, 4, 2, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":false},"display":{"label":"NPWP"}}', 'system'),
('22223333-4444-5555-6666-777788889902', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'selfie_with_id', 'FILE', 'documents', 'Selfie with ID',
 true, 4, 3, 'documents', true, 4, 3, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":5,"max_files":1},"validation":{"required":true},"display":{"label":"Selfie dengan KTP/Passport/KITAS"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440d', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'salary_slip', 'FILE', 'documents', 'Salary slip (latest 3 months)',
 false, 4, 4, 'documents', true, 4, 4, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":10,"max_files":3},"validation":{"required":false},"display":{"label":"Salary Slip"}}', 'system'),
('22223333-4444-5555-6666-777788889903', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'bank_statement_front', 'FILE', 'documents', 'Front page of bank book / m-banking',
 true, 4, 5, 'documents', true, 4, 5, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":5,"max_files":1},"validation":{"required":true},"display":{"label":"Halaman Depan Buku Tabungan/M-Banking"}}', 'system'),
('22223333-4444-5555-6666-777788889904', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'signature_photo', 'FILE', 'documents', 'Signature photo',
 true, 4, 6, 'documents', true, 4, 6, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":true},"display":{"label":"Foto Tanda Tangan"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440e', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'bank_name', 'DROPDOWN', 'financial', 'Bank for disbursement',
 true, 5, 1, 'bank_info', true, 5, 1, 'disbursement', true,
 false, true, false, 'INTERNAL', '{"input":{"searchable":true},"validation":{"required":true},"display":{"label":"Bank Name"}}', 'system'),
('0a1b2c3d-4e5f-6a7b-8c9d-00112233440f', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'account_number', 'TEXT', 'financial', 'Bank account number',
 true, 5, 2, 'bank_info', true, 5, 2, 'disbursement', true,
 false, true, true, 'CONFIDENTIAL', '{"validation":{"required":true,"minLength":10},"display":{"label":"Account Number"}}', 'system');

-- Personal Data (additional per PRD)
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('66667777-8888-9999-0000-111122223001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'first_name', 'TEXT', 'personal', 'Nama Depan',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Depan"}}', 'system'),
('66667777-8888-9999-0000-111122223002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'middle_name', 'TEXT', 'personal', 'Nama Tengah (optional)',
 false, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Tengah"}}', 'system'),
('66667777-8888-9999-0000-111122223003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'last_name', 'TEXT', 'personal', 'Nama Belakang (optional)',
 false, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Belakang"}}', 'system'),
('66667777-8888-9999-0000-111122223004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'birth_place', 'TEXT', 'personal', 'Tempat Lahir',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Tempat Lahir"}}', 'system'),
('66667777-8888-9999-0000-111122223005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'gender', 'SELECT', 'personal', 'Jenis Kelamin',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"M","label":"Laki-laki"},{"value":"F","label":"Perempuan"}]},"validation":{"required":true},"display":{"label":"Jenis Kelamin"}}', 'system'),
('66667777-8888-9999-0000-111122223006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'religion', 'SELECT', 'personal', 'Agama',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"ISLAM","label":"Islam"},{"value":"KRISTEN","label":"Kristen"},{"value":"KATOLIK","label":"Katolik"},{"value":"HINDU","label":"Hindu"},{"value":"BUDDHA","label":"Buddha"},{"value":"KONGHUCU","label":"Konghucu"}]},"validation":{"required":true},"display":{"label":"Agama"}}', 'system'),
('66667777-8888-9999-0000-111122223007', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'id_number', 'TEXT', 'personal', 'No. Identitas',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, true, 'CONFIDENTIAL', '{"validation":{"required":true},"display":{"label":"No. Identitas"}}', 'system'),
('66667777-8888-9999-0000-111122223008', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'npwp', 'TEXT', 'personal', 'NPWP (optional)',
 false, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, true, 'CONFIDENTIAL', '{"display":{"label":"NPWP"}}', 'system'),
('66667777-8888-9999-0000-111122223009', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'citizenship', 'SELECT', 'personal', 'Kewarganegaraan',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"WNI","label":"WNI"},{"value":"WNA","label":"WNA"}]},"validation":{"required":true},"display":{"label":"Kewarganegaraan"}}', 'system'),
('66667777-8888-9999-0000-11112222300a', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'nationality', 'SELECT', 'personal', 'Negara',
 true, 1, 0, 'personal_info', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Negara"}}', 'system'),
('66667777-8888-9999-0000-11112222300b', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'domicile_address', 'TEXT', 'address', 'Alamat Domisili (optional)',
 false, 1, 0, 'personal_address', true, 1, 0, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Alamat Domisili"}}', 'system');

-- Employment aliases per PRD
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('77778888-9999-0000-1111-222233334001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'occupation', 'SELECT', 'employment', 'Pekerjaan (alias)',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Pekerjaan"}}', 'system'),
('77778888-9999-0000-1111-222233334002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'position', 'SELECT', 'employment', 'Jabatan (alias)',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Jabatan"}}', 'system'),
('77778888-9999-0000-1111-222233334003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'office_phone', 'TEXT', 'employment', 'No. Telpon Kantor (alias)',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"No. Telpon Kantor"}}', 'system'),
('77778888-9999-0000-1111-222233334004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'office_ext', 'TEXT', 'employment', 'Ext Kantor (alias)',
 false, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Ext Kantor"}}', 'system'),
('77778888-9999-0000-1111-222233334005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'gross_income', 'CURRENCY', 'employment', 'Penghasilan Kotor per Bulan (alias)',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, true, 'CONFIDENTIAL', '{"input":{"prefix":"Rp","format":"currency"},"display":{"label":"Penghasilan Kotor per Bulan"}}', 'system'),
('77778888-9999-0000-1111-222233334006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'prev_company', 'TEXT', 'employment', 'Perusahaan Sebelumnya (alias)',
 false, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Perusahaan Sebelumnya"}}', 'system');

-- Loan facility
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('88889999-0000-1111-2222-333344445001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'loan_tenor', 'SELECT', 'loan', 'Jangka Waktu',
 true, 3, 4, 'loan_info', true, 3, 4, 'loan_review', true,
 true, false, false, 'INTERNAL', '{"input":{"options":[{"value":6,"label":"6 months"},{"value":12,"label":"12 months"},{"value":24,"label":"24 months"},{"value":36,"label":"36 months"}]},"validation":{"required":true},"display":{"label":"Jangka Waktu"}}', 'system');

-- Disbursement additional
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('99990000-1111-2222-3333-444455556001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'disburse_owner', 'TEXT', 'financial', 'Nama Pemilik Rekening',
 true, 5, 3, 'bank_info', true, 5, 3, 'disbursement', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Pemilik Rekening"}}', 'system');

-- Consent step
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('aaaa0000-bbbb-1111-2222-3333ccccd001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'autodebit_opt_in', 'SELECT', 'consent', 'Aktifkan Autodebet',
 true, 6, 1, 'consent', true, 6, 1, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"NO","label":"Tidak"},{"value":"FULL","label":"Ya, Pembayaran Penuh"}]},"validation":{"required":true},"display":{"label":"Aktifkan Autodebet"}}', 'system'),
('aaaa0000-bbbb-1111-2222-3333ccccd002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'autodebit_account', 'TEXT', 'consent', 'No Rekening Autodebet (conditional)',
 false, 6, 2, 'consent', true, 6, 2, 'verification', false,
 false, true, false, 'INTERNAL', '{"display":{"label":"No Rekening Autodebet"}}', 'system'),
('aaaa0000-bbbb-1111-2222-3333ccccd003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'autodebit_owner', 'TEXT', 'consent', 'Pemilik Rekening Autodebet (conditional)',
 false, 6, 3, 'consent', true, 6, 3, 'verification', false,
 false, true, false, 'INTERNAL', '{"display":{"label":"Pemilik Rekening Autodebet"}}', 'system'),
('aaaa0000-bbbb-1111-2222-3333ccccd004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'referral_code', 'TEXT', 'consent', 'Kode Referral (optional)',
 false, 6, 4, 'consent', true, 6, 4, 'verification', false,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kode Referral"}}', 'system'),
('aaaa0000-bbbb-1111-2222-3333ccccd005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'consent_marketing', 'SELECT', 'consent', 'Persetujuan Promosi',
 true, 6, 5, 'consent', true, 6, 5, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Ya"},{"value":"NO","label":"Tidak"}]},"validation":{"required":true},"display":{"label":"Persetujuan Promosi"}}', 'system'),
('aaaa0000-bbbb-1111-2222-3333ccccd006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'terms_accept', 'SELECT', 'consent', 'Setuju S&K',
 true, 6, 6, 'consent', true, 6, 6, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Setuju"}]},"validation":{"required":true},"display":{"label":"Setuju S&K"}}', 'system');

-- Adjust legacy loan_term to include 6 months option
UPDATE field_masters
SET field_config = '{"input":{"options":[{"value":6,"label":"6 months"},{"value":12,"label":"12 months"},{"value":24,"label":"24 months"},{"value":36,"label":"36 months"}]},"validation":{"required":true},"display":{"label":"Loan Term"}}'
WHERE field_name = 'loan_term' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

-- Dependency rules (show/hide) per PRD
UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"marital_status","equals":"MARRIED"}]}'
WHERE field_name = 'spouse_name' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"autodebit_opt_in","equals":"FULL"}]}'
WHERE field_name IN ('autodebit_account','autodebit_owner') AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

-- Use address_same_as_id as the toggle for domicile fields
UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"address_same_as_id","equals":"NO"}]}'
WHERE field_name IN ('domicile_address') AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"has_mayapada_account","equals":"YES"}]}'
WHERE field_name = 'preferred_branch' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"email","notEmpty":true}]}'
WHERE field_name = 'email_otp' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"id_type","notEmpty":true}]}'
WHERE field_name = 'ktp_photo' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET dependency_rules = '{"visibleWhen":[{"field":"company_phone","notEmpty":true}]}'
WHERE field_name = 'company_phone_ext' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

-- Additional fields from PRD (1:1) - Personal Address (Step 1)
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('33334444-5555-6666-7777-888899990001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'address_ktp', 'TEXT', 'address', 'Alamat sesuai Kartu Identitas',
 true, 1, 6, 'personal_address', true, 1, 6, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Alamat sesuai Kartu Identitas"}}', 'system'),
('33334444-5555-6666-7777-888899990002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'kelurahan_ktp', 'TEXT', 'address', 'Kelurahan/Desa (KTP)',
 true, 1, 7, 'personal_address', true, 1, 7, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kelurahan/Desa"}}', 'system'),
('33334444-5555-6666-7777-888899990003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'kecamatan_ktp', 'TEXT', 'address', 'Kecamatan (KTP)',
 true, 1, 8, 'personal_address', true, 1, 8, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kecamatan"}}', 'system'),
('33334444-5555-6666-7777-888899990004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'city_ktp', 'TEXT', 'address', 'Kota/Kabupaten (KTP)',
 true, 1, 9, 'personal_address', true, 1, 9, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kota/Kabupaten"}}', 'system'),
('33334444-5555-6666-7777-888899990005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'province_ktp', 'TEXT', 'address', 'Provinsi (KTP)',
 true, 1, 10, 'personal_address', true, 1, 10, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Provinsi"}}', 'system'),
('33334444-5555-6666-7777-888899990006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'rt_ktp', 'TEXT', 'address', 'RT (KTP) (optional)',
 false, 1, 11, 'personal_address', true, 1, 11, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RT"}}', 'system'),
('33334444-5555-6666-7777-888899990007', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'rw_ktp', 'TEXT', 'address', 'RW (KTP) (optional)',
 false, 1, 12, 'personal_address', true, 1, 12, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RW"}}', 'system'),
('33334444-5555-6666-7777-888899990008', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'postal_code_ktp', 'TEXT', 'address', 'Kode Pos (KTP)',
 true, 1, 13, 'personal_address', true, 1, 13, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]{5}$"},"display":{"label":"Kode Pos"}}', 'system'),
('33334444-5555-6666-7777-888899990009', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'address_same_as_id', 'SELECT', 'address', 'Alamat domisili sama dengan KTP?',
 true, 1, 14, 'personal_address', true, 1, 14, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Ya"},{"value":"NO","label":"Tidak"}]},"validation":{"required":true},"display":{"label":"Alamat tempat tinggal saat ini sama dengan alamat kartu identitas?"}}', 'system'),
('33334444-5555-6666-7777-88889999000a', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'house_ownership_status', 'SELECT', 'address', 'Status Rumah',
 true, 1, 15, 'personal_address', true, 1, 15, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"OWN","label":"Milik Sendiri"},{"value":"RENT","label":"Sewa"},{"value":"FAMILY","label":"Keluarga"}]},"validation":{"required":true},"display":{"label":"Status Rumah"}}', 'system'),
('33334444-5555-6666-7777-88889999000b', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'home_phone', 'TEXT', 'address', 'No. Telpon Rumah (optional)',
 false, 1, 16, 'personal_address', true, 1, 16, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"No. Telpon Rumah"}}', 'system'),
('33334444-5555-6666-7777-88889999000c', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'mother_maiden_name', 'TEXT', 'personal', 'Nama Gadis Ibu Kandung',
 true, 1, 17, 'personal_info', true, 1, 17, 'verification', true,
 false, true, true, 'CONFIDENTIAL', '{"display":{"label":"Nama Gadis Ibu Kandung"}}', 'system'),
('33334444-5555-6666-7777-88889999000d', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'last_education', 'SELECT', 'personal', 'Pendidikan Terakhir',
 true, 1, 18, 'personal_info', true, 1, 18, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"SMA","label":"SMA"},{"value":"D3","label":"D3"},{"value":"S1","label":"S1"},{"value":"S2","label":"S2"}]} ,"validation":{"required":true},"display":{"label":"Pendidikan Terakhir"}}', 'system'),
('33334444-5555-6666-7777-88889999000e', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'marital_status', 'SELECT', 'personal', 'Status Perkawinan',
 true, 1, 19, 'personal_info', true, 1, 19, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"SINGLE","label":"Belum Kawin"},{"value":"MARRIED","label":"Kawin"},{"value":"DIVORCED","label":"Cerai"}]},"validation":{"required":true},"display":{"label":"Status Perkawinan"}}', 'system'),
('33334444-5555-6666-7777-88889999000f', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'spouse_name', 'TEXT', 'personal', 'Nama Pasangan',
 false, 1, 20, 'personal_info', true, 1, 20, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Pasangan"}}', 'system'),
('33334444-5555-6666-7777-888899990010', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'number_of_dependents', 'TEXT', 'personal', 'Jumlah Tanggungan',
 true, 1, 21, 'personal_info', true, 1, 21, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]+$"},"display":{"label":"Jumlah Tanggungan"}}', 'system');

-- Employment & Company (Step 2) additional
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('44445555-6666-7777-8888-999900001001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'job', 'SELECT', 'employment', 'Pekerjaan',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"PEGAWAI","label":"Pegawai Swasta"},{"value":"PNS","label":"PNS"},{"value":"WIRASWASTA","label":"Wiraswasta"}]},"validation":{"required":true},"display":{"label":"Pekerjaan"}}', 'system'),
('44445555-6666-7777-8888-999900001002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'employment_status', 'SELECT', 'employment', 'Status Pekerjaan',
 true, 2, 0, 'employment_info', true, 2, 0, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"TETAP","label":"Tetap"},{"value":"KONTRAK","label":"Kontrak"},{"value":"LAINNYA","label":"Lainnya"}]},"validation":{"required":true},"display":{"label":"Status Pekerjaan"}}', 'system'),
('44445555-6666-7777-8888-999900001003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'position_rank', 'SELECT', 'employment', 'Jabatan/Golongan/Pangkat',
 true, 2, 4, 'employment_info', true, 2, 4, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"DIREKTUR","label":"Direktur"},{"value":"MANAGER","label":"Manajer"},{"value":"STAFF","label":"Staf"}]},"validation":{"required":true},"display":{"label":"Jabatan/Golongan/Pangkat"}}', 'system'),
('44445555-6666-7777-8888-999900001004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_address', 'TEXT', 'employment', 'Alamat Perusahaan',
 true, 2, 5, 'employment_info', true, 2, 5, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Alamat Perusahaan"}}', 'system'),
('44445555-6666-7777-8888-999900001005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_kelurahan', 'TEXT', 'employment', 'Kelurahan/Desa (Perusahaan)',
 true, 2, 6, 'employment_info', true, 2, 6, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kelurahan/Desa"}}', 'system'),
('44445555-6666-7777-8888-999900001006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_kecamatan', 'TEXT', 'employment', 'Kecamatan (Perusahaan)',
 true, 2, 7, 'employment_info', true, 2, 7, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kecamatan"}}', 'system'),
('44445555-6666-7777-8888-999900001007', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_city', 'TEXT', 'employment', 'Kota/Kabupaten (Perusahaan)',
 true, 2, 8, 'employment_info', true, 2, 8, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kota/Kabupaten"}}', 'system'),
('44445555-6666-7777-8888-999900001008', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_province', 'TEXT', 'employment', 'Provinsi (Perusahaan)',
 true, 2, 9, 'employment_info', true, 2, 9, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Provinsi"}}', 'system'),
('44445555-6666-7777-8888-999900001009', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_country', 'TEXT', 'employment', 'Negara (Perusahaan)',
 true, 2, 10, 'employment_info', true, 2, 10, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Negara"}}', 'system'),
('44445555-6666-7777-8888-99990000100a', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_rt', 'TEXT', 'employment', 'RT (Perusahaan) (optional)',
 false, 2, 11, 'employment_info', true, 2, 11, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RT"}}', 'system'),
('44445555-6666-7777-8888-99990000100b', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_rw', 'TEXT', 'employment', 'RW (Perusahaan) (optional)',
 false, 2, 12, 'employment_info', true, 2, 12, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RW"}}', 'system'),
('44445555-6666-7777-8888-99990000100c', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_postal_code', 'TEXT', 'employment', 'Kode Pos (Perusahaan)',
 true, 2, 13, 'employment_info', true, 2, 13, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]{5}$"},"display":{"label":"Kode Pos"}}', 'system'),
('44445555-6666-7777-8888-99990000100d', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_phone', 'TEXT', 'employment', 'No. Telpon Kantor',
 true, 2, 14, 'employment_info', true, 2, 14, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"No. Telpon Kantor"}}', 'system'),
('44445555-6666-7777-8888-99990000100e', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'company_phone_ext', 'TEXT', 'employment', 'No. Extension Kantor (optional)',
 false, 2, 15, 'employment_info', true, 2, 15, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"No. Extention Kantor"}}', 'system'),
('44445555-6666-7777-8888-99990000100f', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'industry', 'SELECT', 'employment', 'Bidang Usaha',
 true, 2, 16, 'employment_info', true, 2, 16, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"JASA","label":"Jasa Pelayanan"},{"value":"MANUFAKTUR","label":"Manufaktur"},{"value":"PERDAGANGAN","label":"Perdagangan"}]},"validation":{"required":true},"display":{"label":"Bidang Usaha"}}', 'system'),
('44445555-6666-7777-8888-999900001010', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'employment_length_years', 'TEXT', 'employment', 'Lama Bekerja (Tahun)',
 false, 2, 17, 'employment_info', true, 2, 17, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"validation":{"pattern":"^[0-9]+$"},"display":{"label":"Lama Bekerja (Tahun)"}}', 'system'),
('44445555-6666-7777-8888-999900001011', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'employment_length_months', 'TEXT', 'employment', 'Lama Bekerja (Bulan)',
 false, 2, 18, 'employment_info', true, 2, 18, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"validation":{"pattern":"^[0-9]+$"},"display":{"label":"Lama Bekerja (Bulan)"}}', 'system'),
('44445555-6666-7777-8888-999900001012', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'prev_company_name', 'TEXT', 'employment', 'Nama Perusahaan Sebelumnya',
 true, 2, 19, 'employment_info', true, 2, 19, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Perusahaan Sebelumnya"}}', 'system');

-- Emergency Contact (Step 5)
INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES
('55556666-7777-8888-9999-000011112001', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_full_name', 'TEXT', 'contact', 'Nama Lengkap sesuai Kartu Identitas (Kontak Darurat)',
 true, 5, 10, 'emergency_contact', true, 5, 10, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Nama Lengkap sesuai Kartu Identitas"}}', 'system'),
('55556666-7777-8888-9999-000011112002', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_relation', 'SELECT', 'contact', 'Hubungan (Kontak Darurat)',
 true, 5, 11, 'emergency_contact', true, 5, 11, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"SUAMI","label":"Suami"},{"value":"ISTRI","label":"Istri"},{"value":"ORANGTUA","label":"Orang Tua"},{"value":"SAUDARA","label":"Saudara"}]},"validation":{"required":true},"display":{"label":"Hubungan"}}', 'system'),
('55556666-7777-8888-9999-000011112003', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_mobile', 'TEXT', 'contact', 'No. Ponsel (Kontak Darurat)',
 true, 5, 12, 'emergency_contact', true, 5, 12, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"No. Ponsel"}}', 'system'),
('55556666-7777-8888-9999-000011112004', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_address', 'TEXT', 'contact', 'Alamat Rumah (Kontak Darurat)',
 true, 5, 13, 'emergency_contact', true, 5, 13, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Alamat Rumah sesuai Kartu Identitas"}}', 'system'),
('55556666-7777-8888-9999-000011112005', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_kelurahan', 'TEXT', 'contact', 'Kelurahan (Kontak Darurat)',
 true, 5, 14, 'emergency_contact', true, 5, 14, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kelurahan"}}', 'system'),
('55556666-7777-8888-9999-000011112006', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_kecamatan', 'TEXT', 'contact', 'Kecamatan (Kontak Darurat)',
 true, 5, 15, 'emergency_contact', true, 5, 15, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kecamatan"}}', 'system'),
('55556666-7777-8888-9999-000011112007', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_city', 'TEXT', 'contact', 'Kota (Kontak Darurat)',
 true, 5, 16, 'emergency_contact', true, 5, 16, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Kota"}}', 'system'),
('55556666-7777-8888-9999-000011112008', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_province', 'TEXT', 'contact', 'Provinsi (Kontak Darurat)',
 true, 5, 17, 'emergency_contact', true, 5, 17, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Provinsi"}}', 'system'),
('55556666-7777-8888-9999-000011112009', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_country', 'TEXT', 'contact', 'Negara (Kontak Darurat)',
 true, 5, 18, 'emergency_contact', true, 5, 18, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"Negara"}}', 'system'),
('55556666-7777-8888-9999-00001111200a', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_rt', 'TEXT', 'contact', 'RT (Kontak Darurat) (optional)',
 false, 5, 19, 'emergency_contact', true, 5, 19, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RT"}}', 'system'),
('55556666-7777-8888-9999-00001111200b', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_rw', 'TEXT', 'contact', 'RW (Kontak Darurat) (optional)',
 false, 5, 20, 'emergency_contact', true, 5, 20, 'verification', true,
 false, true, false, 'INTERNAL', '{"display":{"label":"RW"}}', 'system'),
('55556666-7777-8888-9999-00001111200c', '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01', 'emergency_postal_code', 'TEXT', 'contact', 'Kode Pos (Kontak Darurat)',
 true, 5, 21, 'emergency_contact', true, 5, 21, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]{5}$"},"display":{"label":"Kode Pos"}}', 'system');

-- Link master data sources by source_name
UPDATE field_masters SET master_data_source_id = (SELECT id FROM master_data_sources WHERE source_name = 'employment_types')
WHERE field_name = 'employment_type' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET master_data_source_id = (SELECT id FROM master_data_sources WHERE source_name = 'loan_purposes')
WHERE field_name = 'loan_purpose' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET master_data_source_id = (SELECT id FROM master_data_sources WHERE source_name = 'banks')
WHERE field_name = 'bank_name' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';

UPDATE field_masters SET master_data_source_id = (SELECT id FROM master_data_sources WHERE source_name = 'branches')
WHERE field_name = 'preferred_branch' AND product_id = '2b6b7f10-0a4a-4f84-bf0b-2e5c5a6b3e01';


