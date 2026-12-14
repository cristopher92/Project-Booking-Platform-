CREATE TABLE bookable_unit (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    property_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    unit_type VARCHAR(20) NOT NULL,
    capacity SMALLINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_bookable_unit_property_id_id
        UNIQUE (property_id, id),
    CONSTRAINT fk_bookable_unit_property_id
        FOREIGN KEY (property_id) REFERENCES property(id) ON DELETE RESTRICT,
    CONSTRAINT chk_bookable_unit_unit_type
        CHECK (unit_type IN ('ENTIRE_PROPERTY', 'ROOM')),
    CONSTRAINT chk_bookable_unit_capacity
        CHECK (capacity > 0),
    CONSTRAINT chk_bookable_unit_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_bookable_unit_property_id
    ON bookable_unit(property_id);

CREATE TABLE bookable_unit_amenity (
    bookable_unit_id BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,

    CONSTRAINT pk_bookable_unit_amenity
        PRIMARY KEY (bookable_unit_id, amenity_id),
    CONSTRAINT fk_bookable_unit_amenity_bookable_unit_id
        FOREIGN KEY (bookable_unit_id)
        REFERENCES bookable_unit(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookable_unit_amenity_amenity_id
        FOREIGN KEY (amenity_id)
        REFERENCES amenity(id) ON DELETE RESTRICT
);

CREATE INDEX idx_bookable_unit_amenity_amenity_id
    ON bookable_unit_amenity(amenity_id);

CREATE TABLE bookable_unit_component (
    parent_unit_id BIGINT NOT NULL,
    component_unit_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,

    CONSTRAINT pk_bookable_unit_component
        PRIMARY KEY (parent_unit_id, component_unit_id),
    CONSTRAINT fk_bookable_unit_component_parent_unit
        FOREIGN KEY (property_id, parent_unit_id)
        REFERENCES bookable_unit(property_id, id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookable_unit_component_component_unit
        FOREIGN KEY (property_id, component_unit_id)
        REFERENCES bookable_unit(property_id, id) ON DELETE RESTRICT,
    CONSTRAINT chk_bookable_unit_component_distinct_units
        CHECK (parent_unit_id <> component_unit_id)
);

CREATE INDEX idx_bookable_unit_component_parent
    ON bookable_unit_component(property_id, parent_unit_id);

CREATE INDEX idx_bookable_unit_component_component
    ON bookable_unit_component(property_id, component_unit_id);

