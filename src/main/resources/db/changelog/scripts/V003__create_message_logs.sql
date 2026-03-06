--liquibase formatted sql

--changeset crdev:V003-create-message-logs
CREATE TABLE message_logs (
    message_key   UUID         PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    tenant_key    UUID         NOT NULL REFERENCES tenants (tenant_key),
    direction     VARCHAR(20)  NOT NULL,
    from_number   VARCHAR(50),
    to_number     VARCHAR(50),
    message_type  VARCHAR(30),
    content       TEXT,
    wa_message_id VARCHAR(200),
    status        VARCHAR(20),
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_message_logs_tenant_key  ON message_logs (tenant_key);
CREATE INDEX idx_message_logs_direction   ON message_logs (direction);
CREATE INDEX idx_message_logs_created_at  ON message_logs (created_at DESC);
CREATE INDEX idx_message_logs_tenant_dir  ON message_logs (tenant_key, direction);
