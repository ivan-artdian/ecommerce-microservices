CREATE TABLE payments (
    id              VARCHAR(50)     PRIMARY KEY,
    order_id        VARCHAR(50)     NOT NULL,
    user_id         VARCHAR(100)    NOT NULL,
    amount          DECIMAL(19, 2)  NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    failure_reason  TEXT,
    created_at      TIMESTAMPTZ     NOT NULL,
    updated_at      TIMESTAMPTZ     NOT NULL
);

CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_user_id ON payments(user_id);
CREATE INDEX idx_payments_status ON payments(status);
