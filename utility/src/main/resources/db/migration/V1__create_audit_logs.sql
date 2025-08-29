CREATE TABLE IF NOT EXISTS audit_logs (
  id varchar(64) primary key,
  occurred_at timestamptz not null,
  username varchar(128),
  action varchar(64),
  resource varchar(128),
  correlation_id varchar(128),
  http_method varchar(16),
  path varchar(256),
  client_ip varchar(64),
  before_json text,
  after_json text,
  status varchar(16) not null,
  error_message varchar(512),
  duration_ms bigint
);