CREATE TABLE property_image (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    property_id BIGINT NOT NULL,
    storage_key VARCHAR(500) NOT NULL,
    alt_text VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_property_image_property_id
        FOREIGN KEY (property_id) REFERENCES property(id) ON DELETE RESTRICT,
    CONSTRAINT chk_property_image_sort_order
        CHECK (sort_order >= 0)
);

CREATE INDEX idx_property_image_property_id
    ON property_image(property_id);

CREATE UNIQUE INDEX uq_property_image_primary_per_property
    ON property_image(property_id)
    WHERE is_primary;

CREATE TABLE amenity (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    category VARCHAR(50),
    icon_key VARCHAR(100),

    CONSTRAINT uq_amenity_name UNIQUE (name)
);

CREATE TABLE property_amenity (
    property_id BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,

    CONSTRAINT pk_property_amenity PRIMARY KEY (property_id, amenity_id),
    CONSTRAINT fk_property_amenity_property_id
        FOREIGN KEY (property_id) REFERENCES property(id) ON DELETE RESTRICT,
    CONSTRAINT fk_property_amenity_amenity_id
        FOREIGN KEY (amenity_id) REFERENCES amenity(id) ON DELETE RESTRICT
);

CREATE INDEX idx_property_amenity_amenity_id
    ON property_amenity(amenity_id);
