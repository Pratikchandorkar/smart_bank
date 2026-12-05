
CREATE TABLE bank_transactions (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    beneficiary_reference VARCHAR(100) NOT NULL,
    new_beneficiary BOOLEAN NOT NULL DEFAULT FALSE,
    location_code VARCHAR(50),
    device_reference VARCHAR(100),
    risk_score INTEGER NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    suspicious BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_transaction_customer
        FOREIGN KEY (customer_id) REFERENCES users(id),

    CONSTRAINT chk_transaction_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transaction_risk_score
        CHECK (risk_score BETWEEN 0 AND 100)
);

CREATE INDEX idx_transactions_customer
    ON bank_transactions(customer_id);

CREATE INDEX idx_transactions_created_at
    ON bank_transactions(created_at);

CREATE INDEX idx_transactions_suspicious
    ON bank_transactions(suspicious);


CREATE TABLE fraud_alerts (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL,
    risk_score INTEGER NOT NULL,
    reason TEXT NOT NULL,
    reviewed_by UUID,
    created_at TIMESTAMP NOT NULL,
    reviewed_at TIMESTAMP,

    CONSTRAINT fk_alert_transaction
        FOREIGN KEY (transaction_id) REFERENCES bank_transactions(id),

    CONSTRAINT fk_alert_reviewer
        FOREIGN KEY (reviewed_by) REFERENCES users(id)
);

CREATE INDEX idx_fraud_alerts_status
    ON fraud_alerts(status);

CREATE INDEX idx_fraud_alerts_created_at
    ON fraud_alerts(created_at);
