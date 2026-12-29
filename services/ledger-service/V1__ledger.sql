CREATE TABLE IF NOT EXISTS accounts (
 id UUID PRIMARY KEY, owner_id UUID NOT NULL, currency CHAR(3) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_accounts_owner ON accounts(owner_id);
CREATE TABLE IF NOT EXISTS journal_entries (
 id UUID PRIMARY KEY, transaction_id UUID NOT NULL, account_id UUID NOT NULL REFERENCES accounts(id),
 direction VARCHAR(6) NOT NULL CHECK(direction IN ('DEBIT','CREDIT')),
 amount_minor BIGINT NOT NULL CHECK(amount_minor > 0), currency CHAR(3) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_journal_account ON journal_entries(account_id,currency);
CREATE INDEX IF NOT EXISTS idx_journal_transaction ON journal_entries(transaction_id);
