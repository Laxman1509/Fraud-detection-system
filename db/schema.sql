CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(100) NOT NULL UNIQUE,
    user_id VARCHAR(100) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    location VARCHAR(120) NOT NULL,
    channel VARCHAR(40) NOT NULL,
    device_id VARCHAR(120) NOT NULL,
    score DOUBLE PRECISION NOT NULL,
    decision VARCHAR(20) NOT NULL,
    triggered_rules VARCHAR(500) NOT NULL,
    alert_raised BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_transaction_id ON audit_logs (transaction_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_decision ON audit_logs (decision);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs (created_at DESC);
