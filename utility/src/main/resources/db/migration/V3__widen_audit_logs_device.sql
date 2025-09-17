-- Widen columns to avoid truncation on long User-Agent/device strings
ALTER TABLE audit_logs
  ALTER COLUMN device TYPE varchar(256);

-- Optionally widen action if needed for future-proofing
ALTER TABLE audit_logs
  ALTER COLUMN action TYPE varchar(128);

