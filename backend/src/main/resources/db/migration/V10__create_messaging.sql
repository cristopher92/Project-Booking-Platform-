CREATE TABLE conversation (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_user_id BIGINT NOT NULL,
    host_user_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_conversation_customer_user_id
        FOREIGN KEY (customer_user_id)
        REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_conversation_host_user_id
        FOREIGN KEY (host_user_id)
        REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_conversation_property_id
        FOREIGN KEY (property_id)
        REFERENCES property(id) ON DELETE RESTRICT
);

CREATE INDEX idx_conversation_customer_user_id
    ON conversation(customer_user_id);

CREATE INDEX idx_conversation_host_user_id
    ON conversation(host_user_id);

CREATE INDEX idx_conversation_property_id
    ON conversation(property_id);

CREATE TABLE message (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_user_id BIGINT NOT NULL,
    body TEXT NOT NULL,
    sent_at TIMESTAMPTZ NOT NULL,
    read_at TIMESTAMPTZ,

    CONSTRAINT fk_message_conversation_id
        FOREIGN KEY (conversation_id)
        REFERENCES conversation(id) ON DELETE RESTRICT,
    CONSTRAINT fk_message_sender_user_id
        FOREIGN KEY (sender_user_id)
        REFERENCES app_user(id) ON DELETE RESTRICT
);

CREATE INDEX idx_message_conversation_id
    ON message(conversation_id);

CREATE INDEX idx_message_sender_user_id
    ON message(sender_user_id);
