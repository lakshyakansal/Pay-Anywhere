CREATE TABLE IF NOT EXISTS transfers (
 id UUID PRIMARY KEY, customer_id UUID NOT NULL, source_account_id UUID NOT NULL,
 destination_account_id UUID NOT NULL, amount_minor BIGINT NOT NULL CHECK(amount_minor > 0),
 currency CHAR(3) NOT NULL, status VARCHAR(20) NOT NULL,
 idempotency_key VARCHAR(120) NOT NULL UNIQUE, memo VARCHAR(180) NOT NULL DEFAULT '',
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_transfers_customer_created ON transfers(customer_id,created_at DESC);
