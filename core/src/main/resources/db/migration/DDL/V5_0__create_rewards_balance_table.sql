CREATE TABLE IF NOT EXISTS rewards_balance (
  id VARCHAR(36) PRIMARY KEY,
  phone VARCHAR(20) NOT NULL,
  card_last4 VARCHAR(4) NOT NULL,
  available INTEGER NOT NULL,
  expiring INTEGER NOT NULL,
  expiry_date VARCHAR(10),
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_rewards_phone_last4 ON rewards_balance(phone, card_last4);


