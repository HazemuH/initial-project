-- Purpose: Add local dedup columns for applicant NIK and last reject context
-- Rationale: Enable fast local dedup check on submission
-- Notes: Idempotent; UTC timezone; indexes for performance
SET timezone = 'UTC';

alter table if exists customer_applications
    add column if not exists applicant_nik varchar(32);

alter table if exists customer_applications
    add column if not exists applicant_last_reject_at timestamptz;

alter table if exists customer_applications
    add column if not exists applicant_last_reject_source varchar(32);

create index if not exists idx_customer_applications_applicant_nik
    on customer_applications(applicant_nik);

create index if not exists idx_customer_applications_nik_status
    on customer_applications(applicant_nik, status);

