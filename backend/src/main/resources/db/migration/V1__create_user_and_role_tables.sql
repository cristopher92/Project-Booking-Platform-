CREATE TABLE app_user (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL ,
    phone VARCHAR(30) NULL,
    user_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    host_status VARCHAR(20) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_app_user_user_status CHECK ( user_status IN ('ACTIVE', 'SUSPENDED') ),
    CONSTRAINT chk_app_user_host_status CHECK ( host_status IS NULL
        OR host_status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED') )
);

CREATE TABLE app_role (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE user_role (
    user_id BIGINT  NOT NULL ,
    role_id BIGINT  NOT NULL ,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_user_role PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE ,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES app_role(id) ON DELETE RESTRICT
);