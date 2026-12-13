CREATE TABLE IF NOT EXISTS credit_request (
    reference UUID PRIMARY KEY,
    submission_id UUID NOT NULL,
    customer_id VARCHAR(255) NOT NULL,
    customer_label VARCHAR(255) NOT NULL,
    amount DECIMAL(14, 2) NOT NULL CHECK (amount > 0),
    duration_months INTEGER NOT NULL CHECK (duration_months BETWEEN 1 AND 360),
    channel VARCHAR(8) NOT NULL CHECK (channel IN ('ANGULAR', 'TELEGRAM')),
    status VARCHAR(8) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'REFUSED')),
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    decided_at TIMESTAMP WITH TIME ZONE,
    decision_reason VARCHAR(500),
    decided_by VARCHAR(255),
    UNIQUE (customer_id, submission_id),
    CHECK ((status = 'PENDING' AND decided_at IS NULL AND decision_reason IS NULL AND decided_by IS NULL)
        OR (status <> 'PENDING' AND decided_at IS NOT NULL AND decision_reason IS NOT NULL AND decided_by IS NOT NULL))
);
CREATE INDEX IF NOT EXISTS credit_customer_date ON credit_request (customer_id, submitted_at);
CREATE INDEX IF NOT EXISTS credit_deposit_date ON credit_request (submitted_at);

CREATE TABLE IF NOT EXISTS credit_outbox (
    sequence_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference UUID NOT NULL,
    payload CLOB NOT NULL
);

CREATE TABLE IF NOT EXISTS telegram_link (
    customer_id VARCHAR(255) PRIMARY KEY,
    customer_label VARCHAR(255) NOT NULL,
    telegram_id BIGINT NOT NULL UNIQUE,
    link_id UUID NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS telegram_link_code (
    customer_id VARCHAR(255) PRIMARY KEY,
    customer_label VARCHAR(255) NOT NULL,
    code_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);
