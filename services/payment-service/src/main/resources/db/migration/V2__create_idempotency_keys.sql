CREATE TABLE idempotency_keys (
    key             VARCHAR(100)    PRIMARY KEY,
    payment_id      VARCHAR(50)     NOT NULL,
    response_body   TEXT            NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL
);
