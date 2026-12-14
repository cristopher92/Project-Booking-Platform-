ALTER TABLE conversation
    ADD CONSTRAINT chk_conversation_different_users
        CHECK (customer_user_id <> host_user_id);


ALTER TABLE conversation
    ADD CONSTRAINT uq_conversation_customer_host_property
        UNIQUE (customer_user_id, host_user_id, property_id);

ALTER TABLE message
    ADD CONSTRAINT chk_message_body_not_empty
        CHECK (length(trim(body)) > 0);


DROP INDEX idx_message_conversation_id;

CREATE INDEX idx_message_conversation_sent_at
    ON message(conversation_id, sent_at);
