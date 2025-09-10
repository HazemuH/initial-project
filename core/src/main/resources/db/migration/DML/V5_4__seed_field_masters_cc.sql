-- V1_4 DML - Field Masters (CC minimal set for end-to-end flows)

-- Product CC id: 5c7d8e90-1a2b-4c3d-9e0f-1234567890ab

INSERT INTO field_masters (
    id, product_id, field_name, field_type, field_category, description,
    is_mandatory, customer_step_number, customer_display_order, customer_section, customer_visible,
    admin_step_number, admin_display_order, admin_section, admin_visible,
    admin_can_revise, customer_revision_required, is_sensitive_data, sensitivity_level,
    field_config, created_by
) VALUES

-- Step 1: Domicile Verification
('cc-0001-domicile-postal', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'domicile_postal_code', 'SEARCH_DROPDOWN', 'screening', 'Current domicile postal code',
 true, 1, 1, 'screening', true, 1, 1, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^[0-9]{5}$"},"display":{"label":"Kode Pos"}}', 'system'),

-- Step 2: Card Selection & Credit Limit band (simplified)
('cc-0002-card-type', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'card_type', 'SELECT', 'card', 'Selected credit card product',
 true, 2, 1, 'card_selection', true, 1, 2, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"MY_GOLD","label":"myGOLD"},{"value":"MY_PLATINUM","label":"myPLATINUM"},{"value":"MY_SIGNATURE","label":"mySIGNATURE"}]},"validation":{"required":true},"display":{"label":"Pilih Kartu"}}', 'system'),
('cc-0003-credit-limit-band', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'credit_limit_band', 'RADIO', 'card', 'Requested credit limit band',
 true, 2, 2, 'card_selection', true, 1, 3, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"BELOW_50M","label":"Dibawah Rp 50 juta"},{"value":"ABOVE_50M","label":"Diatas Rp 50 juta"}]},"validation":{"required":true},"display":{"label":"Limit Kredit"}}', 'system'),

-- Step 3: Documents
('cc-0101-id_type', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'id_type', 'SELECT', 'documents', 'ID Type selection',
 true, 3, 1, 'documents', true, 3, 1, 'document_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"KTP","label":"KTP"},{"value":"PASSPORT","label":"Passport"},{"value":"KITAS","label":"KITAS"}]},"validation":{"required":true},"display":{"label":"Jenis Identitas"}}', 'system'),
('cc-0102-ktp-photo', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'ktp_photo', 'FILE', 'documents', 'KTP photo/scan',
 true, 3, 2, 'documents', true, 3, 2, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":true},"display":{"label":"KTP/KITAS/Passport"}}', 'system'),
('cc-0103-npwp-photo', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'npwp_photo', 'FILE', 'documents', 'NPWP photo (conditional)',
 false, 3, 3, 'documents', true, 3, 3, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":false},"display":{"label":"NPWP"}}', 'system'),
('cc-0104-selfie-id', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'selfie_with_id', 'FILE', 'documents', 'Selfie with ID',
 true, 3, 4, 'documents', true, 3, 4, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":true},"display":{"label":"Selfie dengan Identitas"}}', 'system'),
('cc-0105-signature-photo', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'signature_photo', 'FILE', 'documents', 'Signature photo',
 true, 3, 5, 'documents', true, 3, 5, 'document_review', true,
 false, true, true, 'CONFIDENTIAL', '{"file":{"accept":"image/*,.pdf","max_size_mb":2,"max_files":1},"validation":{"required":true},"display":{"label":"Tanda Tangan"}}', 'system'),

-- Step 4: Personal Information (subset)
('cc-0201-full-name', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'full_name', 'TEXT', 'personal', 'Full name as per ID',
 true, 4, 1, 'personal_info', true, 1, 1, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"minLength":3},"display":{"label":"Nama Lengkap"}}', 'system'),
('cc-0202-email', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'email', 'EMAIL', 'personal', 'Email address',
 true, 4, 2, 'personal_info', true, 1, 2, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"email":true},"display":{"label":"Email"}}', 'system'),
('cc-0203-phone', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'phone_number', 'PHONE', 'personal', 'Mobile phone number',
 true, 4, 3, 'personal_info', true, 1, 3, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true,"pattern":"^08[0-9]{8,11}$"},"display":{"label":"No. Ponsel"}}', 'system'),
('cc-0204-birth-date', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'birth_date', 'DATE', 'personal', 'Date of birth',
 true, 4, 4, 'personal_info', true, 1, 4, 'verification', true,
 false, true, false, 'INTERNAL', '{"input":{"type":"date"},"validation":{"required":true,"minAge":21,"maxAge":65},"display":{"label":"Tanggal Lahir"}}', 'system'),
('cc-0205-id-number', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'id_number', 'TEXT', 'personal', 'Identity number',
 true, 4, 5, 'personal_info', true, 1, 5, 'verification', true,
 false, true, true, 'CONFIDENTIAL', '{"validation":{"required":true},"display":{"label":"No. Identitas"}}', 'system'),

-- Step 5: Employment & Financial (subset)
('cc-0301-employment-status', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'employment_status', 'SELECT', 'employment', 'Employment status',
 true, 5, 1, 'employment_info', true, 2, 1, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"PERMANENT","label":"Tetap"},{"value":"CONTRACT","label":"Kontrak"},{"value":"OTHER","label":"Lainnya"}]},"validation":{"required":true},"display":{"label":"Status Pekerjaan"}}', 'system'),
('cc-0302-employer', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'employer_name', 'TEXT', 'employment', 'Employer/Company name',
 true, 5, 2, 'employment_info', true, 2, 2, 'financial_review', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true},"display":{"label":"Nama Perusahaan"}}', 'system'),
('cc-0303-gross-income', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'gross_income', 'CURRENCY', 'employment', 'Gross monthly income',
 true, 5, 3, 'employment_info', true, 2, 3, 'financial_review', true,
 false, true, true, 'CONFIDENTIAL', '{"input":{"prefix":"Rp","format":"currency"},"validation":{"required":true,"min":0},"display":{"label":"Penghasilan Kotor / Bulan"}}', 'system'),

-- Step 6: Emergency Contact (subset)
('cc-0401-emg-name', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'emergency_full_name', 'TEXT', 'contact', 'Emergency contact full name',
 true, 6, 1, 'emergency_contact', true, 5, 1, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true},"display":{"label":"Nama Kontak Darurat"}}', 'system'),
('cc-0402-emg-phone', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'emergency_mobile', 'PHONE', 'contact', 'Emergency contact mobile',
 true, 6, 2, 'emergency_contact', true, 5, 2, 'verification', true,
 false, true, false, 'INTERNAL', '{"validation":{"required":true},"display":{"label":"No. HP Kontak Darurat"}}', 'system'),

-- Step 7: Optional Additional Card (toggle only, details can be expanded later)
('cc-0501-additional-card', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'additional_card', 'SELECT', 'additional', 'Apply additional card?',
 false, 7, 1, 'additional_card', true, 6, 1, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Ya"},{"value":"NO","label":"Tidak"}]},"display":{"label":"Kartu Tambahan"}}', 'system'),

-- Step 8: Auto-Payment & Consents (subset)
('cc-0601-auto-debit', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'auto_debit_option', 'SELECT', 'consent', 'Auto-payment setup',
 false, 8, 1, 'consent', true, 6, 2, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"NONE","label":"Tidak"},{"value":"MINIMUM","label":"Ya, Minimum"},{"value":"FULL","label":"Ya, Penuh"}]},"display":{"label":"Autodebet"}}', 'system'),
('cc-0602-billing-address-option', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'billing_address_option', 'SELECT', 'consent', 'Billing/Delivery address option',
 true, 8, 2, 'consent', true, 6, 3, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"OFFICE","label":"Office"},{"value":"CORRESPONDENCE","label":"Correspondence"}]},"validation":{"required":true},"display":{"label":"Alamat Pengiriman"}}', 'system'),
('cc-0603-terms-accept', '5c7d8e90-1a2b-4c3d-9e0f-1234567890ab', 'terms_accept', 'SELECT', 'consent', 'Agree to Terms & Conditions',
 true, 8, 3, 'consent', true, 6, 4, 'verification', false,
 false, true, false, 'INTERNAL', '{"input":{"options":[{"value":"YES","label":"Setuju"}]},"validation":{"required":true},"display":{"label":"Setuju S&K"}}', 'system');


