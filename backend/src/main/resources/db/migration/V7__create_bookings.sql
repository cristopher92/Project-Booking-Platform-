CREATE TABLE booking (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    property_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL ,
    cancellation_policy_id BIGINT,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    guest_count SMALLINT NOT NULL,
    total_amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    booking_status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    penalty_amount NUMERIC(12,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_booking_id_property_id
        UNIQUE (id, property_id),
    CONSTRAINT fk_booking_property_id
        FOREIGN KEY (property_id)
        REFERENCES property(id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_user_id
        FOREIGN KEY (user_id)
        REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_cancellation_policy_id
        FOREIGN KEY (cancellation_policy_id)
        REFERENCES cancellation_policy(id) ON DELETE RESTRICT,
    CONSTRAINT chk_booking_dates
        CHECK (check_out > check_in),
    CONSTRAINT chk_booking_guest_count
        CHECK (guest_count > 0),
    CONSTRAINT chk_booking_total_amount
        CHECK (total_amount >= 0),
    CONSTRAINT chk_booking_status
        CHECK (booking_status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'EXPIRED')),
    CONSTRAINT chk_booking_penalty_amount
        CHECK (penalty_amount >= 0),
    CONSTRAINT chk_booking_currency
        CHECK ( currency ~ '^[A-Z]{3}$' )
);

CREATE INDEX idx_booking_property_id
    ON booking(property_id);

CREATE INDEX idx_booking_user_id
    ON booking(user_id);

CREATE INDEX idx_booking_cancellation_policy_id
    ON booking(cancellation_policy_id);

CREATE TABLE booking_item (
    property_id BIGINT NOT NULL,
    booking_id BIGINT NOT NULL,
    bookable_unit_id BIGINT NOT NULL,
    subtotal_amount NUMERIC(12,2) NOT NULL,
    unit_name_snapshot VARCHAR(120) NOT NULL,

    CONSTRAINT pk_booking_item
        PRIMARY KEY (booking_id, bookable_unit_id),
    CONSTRAINT fk_booking_item_booking
        FOREIGN KEY (booking_id, property_id)
        REFERENCES booking(id, property_id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_item_bookable_unit
        FOREIGN KEY (property_id, bookable_unit_id)
        REFERENCES bookable_unit(property_id, id) ON DELETE RESTRICT,
    CONSTRAINT chk_booking_item_subtotal_amount
        CHECK (subtotal_amount >= 0)
);

CREATE INDEX idx_booking_item_booking_property
    ON booking_item(booking_id, property_id);

CREATE INDEX idx_booking_item_property_unit
    ON booking_item(property_id, bookable_unit_id);

CREATE TABLE booking_item_night (
    booking_id BIGINT NOT NULL,
    bookable_unit_id BIGINT NOT NULL,
    stay_date DATE NOT NULL,
    price NUMERIC(12,2) NOT NULL,

    CONSTRAINT pk_booking_item_night
        PRIMARY KEY (booking_id, bookable_unit_id, stay_date),
    CONSTRAINT fk_booking_item_night_booking_item
        FOREIGN KEY (booking_id, bookable_unit_id)
        REFERENCES booking_item(booking_id, bookable_unit_id) ON DELETE RESTRICT,
    CONSTRAINT chk_booking_item_night_price
        CHECK (price >= 0)
);
