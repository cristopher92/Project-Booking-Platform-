CREATE TABLE payment (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    provider VARCHAR(30) NOT NULL,
    provider_session_id VARCHAR(255) NOT NULL,
    provider_payment_id VARCHAR(255),
    amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    refunded_amount NUMERIC(12,2) NOT NULL  DEFAULT 0,
    refunded_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_booking_id
        FOREIGN KEY (booking_id)
        REFERENCES booking(id) ON DELETE RESTRICT,
    CONSTRAINT uq_payment_provider_session
        UNIQUE (provider, provider_session_id),
    CONSTRAINT uq_payment_provider_payment
        UNIQUE (provider, provider_payment_id),
    CONSTRAINT chk_payment_provider
        CHECK (provider IN ('STRIPE')),
    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),
    CONSTRAINT chk_payment_status
        CHECK (payment_status IN ('PENDING', 'SUCCEEDED', 'FAILED', 'EXPIRED', 'REFUNDED')),
    CONSTRAINT chk_payment_refunded_amount
        CHECK (refunded_amount >= 0 AND refunded_amount <= amount),
    CONSTRAINT chk_payment_currency
        CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE UNIQUE INDEX uq_payment_succeeded_per_booking
    ON payment(booking_id)
    WHERE payment_status = 'SUCCEEDED';

CREATE INDEX idx_payment_booking_id
    ON payment(booking_id);
