CREATE TABLE IF NOT EXISTS credit_notification (
    event_id UUID PRIMARY KEY,
    reference UUID NOT NULL,
    customer_id VARCHAR(255) NOT NULL,
    status VARCHAR(8) NOT NULL CHECK (status IN ('ACCEPTED', 'REFUSED')),
    reason VARCHAR(500) NOT NULL,
    decided_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX IF NOT EXISTS notification_customer_date ON credit_notification (customer_id, decided_at);
