CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    account_code VARCHAR(40) NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE financial_transactions (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    source_account_id UUID NOT NULL REFERENCES accounts(id),
    destination_account_id UUID NOT NULL REFERENCES accounts(id),
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    status VARCHAR(24) NOT NULL,
    description VARCHAR(240),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT different_accounts CHECK (source_account_id <> destination_account_id)
);

CREATE INDEX idx_transactions_created_at ON financial_transactions(created_at DESC);
CREATE INDEX idx_transactions_status ON financial_transactions(status);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL REFERENCES financial_transactions(id),
    account_id UUID NOT NULL REFERENCES accounts(id),
    entry_type VARCHAR(8) NOT NULL CHECK (entry_type IN ('DEBIT','CREDIT')),
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_journal_transaction ON journal_entries(transaction_id);
CREATE INDEX idx_journal_account ON journal_entries(account_id);

CREATE TABLE audit_events (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL REFERENCES financial_transactions(id),
    event_type VARCHAR(64) NOT NULL,
    details VARCHAR(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_transaction_time ON audit_events(transaction_id, created_at);

INSERT INTO accounts(id, account_code, currency) VALUES
('10000000-0000-0000-0000-000000000001', 'DEMO-CHECKING-001', 'USD'),
('10000000-0000-0000-0000-000000000002', 'DEMO-CHECKING-002', 'USD'),
('10000000-0000-0000-0000-000000000003', 'DEMO-CHECKING-003', 'USD');
