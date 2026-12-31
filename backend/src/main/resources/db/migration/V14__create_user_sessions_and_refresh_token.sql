CREATE TABLE user_session (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_used_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ NULL,
    revoke_reason VARCHAR(50) NULL,
    ip_address INET NULL,
    user_agent TEXT NULL,

    CONSTRAINT ch_user_session_expires_at_after_created
        CHECK (expires_at > created_at),

    CONSTRAINT ch_user_session_last_used_at_after_created
        CHECK (last_used_at >= created_at),

    CONSTRAINT ch_user_session_revoke_integrity
        CHECK (revoke_reason IS NULL OR revoked_at IS NOT NULL),

    CONSTRAINT fk_user_session_user_id
        FOREIGN KEY (user_id)
        REFERENCES app_user(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_user_session_user_id
    ON user_session(user_id);

CREATE INDEX idx_user_session_active
    ON user_session(user_id, expires_at)
    WHERE revoked_at IS NULL;


CREATE TABLE refresh_token (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_id BIGINT NOT NULL,
    token_hash BYTEA NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ NULL,
    revoked_at TIMESTAMPTZ NULL,
    replaced_by_token_id BIGINT NULL,

    CONSTRAINT uq_refresh_token_token_hash
        UNIQUE (token_hash),

    CONSTRAINT ch_refresh_token_hash_length
        CHECK (octet_length(token_hash) = 32),

    CONSTRAINT ch_refresh_token_expires_at_after_issued
        CHECK (expires_at > issued_at),

    CONSTRAINT ch_refresh_token_used_at_after_issued
        CHECK (used_at IS NULL OR used_at >= issued_at),

    CONSTRAINT ch_refresh_token_revoked_at_after_issued
        CHECK (revoked_at IS NULL OR revoked_at >= issued_at),

    CONSTRAINT fk_refresh_token_session_id
        FOREIGN KEY (session_id)
        REFERENCES user_session(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_refresh_token_replaced_by
        FOREIGN KEY (replaced_by_token_id)
        REFERENCES refresh_token(id)
        ON DELETE SET NULL
);

CREATE INDEX idx_refresh_token_session_id
    ON refresh_token(session_id);

CREATE INDEX idx_refresh_token_active
    ON refresh_token(session_id, expires_at)
    WHERE used_at IS NULL AND revoked_at IS NULL;

CREATE UNIQUE INDEX uq_refresh_token_active_per_session
    ON refresh_token(session_id)
    WHERE used_at IS NULL AND revoked_at IS NULL;
