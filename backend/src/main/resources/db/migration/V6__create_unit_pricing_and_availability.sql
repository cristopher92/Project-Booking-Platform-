CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE unit_availability (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bookable_unit_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_unit_availability_bookable_unit_id
        FOREIGN KEY (bookable_unit_id)
        REFERENCES bookable_unit(id) ON DELETE RESTRICT,
    CONSTRAINT chk_unit_availability_dates
        CHECK (end_date > start_date),
    CONSTRAINT chk_unit_availability_reason
        CHECK (reason IN ('HOST_BLOCK', 'MAINTENANCE', 'OTHER')),
    CONSTRAINT ex_unit_availability_no_overlapping_periods
        EXCLUDE USING gist (
            bookable_unit_id WITH =,
            daterange(start_date, end_date, '[)') WITH &&
        )
);

CREATE INDEX idx_unit_availability_bookable_unit_id
    ON unit_availability(bookable_unit_id);

CREATE TABLE unit_price (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bookable_unit_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    price_per_night NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_unit_price_bookable_unit_id
        FOREIGN KEY (bookable_unit_id)
        REFERENCES bookable_unit(id) ON DELETE RESTRICT,
    CONSTRAINT chk_unit_price_dates
        CHECK (end_date > start_date),
    CONSTRAINT chk_unit_price_amount
        CHECK (price_per_night >= 0),
    CONSTRAINT chk_unit_price_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ex_unit_price_no_overlapping_periods
        EXCLUDE USING gist (
            bookable_unit_id WITH =,
            daterange(start_date, end_date, '[)') WITH &&
        )
);

CREATE INDEX idx_unit_price_bookable_unit_id
    ON unit_price(bookable_unit_id);
