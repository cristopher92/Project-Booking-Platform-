CREATE TABLE review (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    rating SMALLINT NOT NULL,
    comment TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_review_booking_id
        UNIQUE (booking_id),
    CONSTRAINT fk_review_booking_id
        FOREIGN KEY (booking_id)
        REFERENCES booking(id) ON DELETE RESTRICT,
    CONSTRAINT chk_review_rating
        CHECK (rating BETWEEN 1 AND 5)
);
