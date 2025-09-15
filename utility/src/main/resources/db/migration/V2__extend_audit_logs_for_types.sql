ALTER TABLE audit_logs
  ADD COLUMN IF NOT EXISTS event_type varchar(32), -- CHANGES, USER_LOGIN, SYSTEM, USER_ACCESS
  ADD COLUMN IF NOT EXISTS role varchar(64),
  ADD COLUMN IF NOT EXISTS module varchar(128),
  ADD COLUMN IF NOT EXISTS action_details text,
  ADD COLUMN IF NOT EXISTS device varchar(64);

CREATE INDEX IF NOT EXISTS idx_audit_logs_occurred_at ON audit_logs(occurred_at);
CREATE INDEX IF NOT EXISTS idx_audit_logs_username ON audit_logs(username);
CREATE INDEX IF NOT EXISTS idx_audit_logs_event_type ON audit_logs(event_type);
CREATE INDEX IF NOT EXISTS idx_audit_logs_module ON audit_logs(module);

