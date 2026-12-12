CREATE TABLE cancellation_policy (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    free_cancellation_hours INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 1,
    penalty_percentage NUMERIC(5,2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_cancellation_policy_free_hours CHECK (free_cancellation_hours >= 0),
    CONSTRAINT chk_cancellation_policy_version CHECK (version >= 1),
    CONSTRAINT chk_cancellation_policy_penalty CHECK (penalty_percentage BETWEEN 0 AND 100),
    CONSTRAINT uq_cancellation_policy_name_version UNIQUE (name, version)
);

CREATE TABLE property (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    host_id BIGINT NOT NULL,
    cancellation_policy_id BIGINT,
    name VARCHAR(150) NOT NULL ,
    description TEXT  ,
    property_type VARCHAR(20) NOT NULL ,
    address_line VARCHAR(255) NOT NULL ,
    postal_code VARCHAR(20) NOT NULL ,
    city VARCHAR(100) NOT NULL ,
    country_code VARCHAR(2) NOT NULL ,
    state_province VARCHAR(100),
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_property_host_id FOREIGN KEY (host_id) REFERENCES app_user(id) ON DELETE RESTRICT ,
    CONSTRAINT fk_property_cancellation_policy_id FOREIGN KEY (cancellation_policy_id) REFERENCES cancellation_policy(id) ON DELETE RESTRICT ,
    CONSTRAINT chk_property_property_type CHECK ( property_type IN ('HOTEL', 'APARTMENT')),
    CONSTRAINT chk_property_status CHECK ( status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED', 'INACTIVE')),
    CONSTRAINT chk_property_latitude CHECK ( latitude BETWEEN  -90 AND 90),
    CONSTRAINT chk_property_longitude CHECK ( longitude BETWEEN  -180 AND 180),
    CONSTRAINT chk_property_coordinates CHECK ( (latitude IS NULL  AND longitude IS NULL ) OR (latitude IS NOT NULL  AND longitude IS NOT NULL )),
    CONSTRAINT chk_property_country_code CHECK ( country_code ~ '^[A-Z]{2}$')
);
    CREATE INDEX idx_property_host_id ON property(host_id);
    CREATE INDEX idx_property_cancellation_policy_id ON property(cancellation_policy_id);

