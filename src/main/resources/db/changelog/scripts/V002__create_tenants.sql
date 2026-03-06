--liquibase formatted sql

--changeset crdev:V002-create-tenants
CREATE TABLE tenants (
    tenant_key      UUID         PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    name            VARCHAR(200) NOT NULL,
    api_key         VARCHAR(100) NOT NULL UNIQUE,
    phone_number_id VARCHAR(50)  NOT NULL,
    access_token    TEXT         NOT NULL,
    verify_token    VARCHAR(100) NOT NULL,
    callback_url    TEXT,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tenants_api_key ON tenants (api_key);
CREATE INDEX idx_tenants_active  ON tenants (active);

--changeset crdev:V002-create-tenant-allowed-message-types
CREATE TABLE tenant_allowed_message_types (
    tenant_key   UUID        NOT NULL REFERENCES tenants (tenant_key) ON DELETE CASCADE,
    message_type VARCHAR(50) NOT NULL,
    PRIMARY KEY (tenant_key, message_type)
);
