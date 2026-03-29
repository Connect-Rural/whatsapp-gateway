--liquibase formatted sql

--changeset crdev:V007-create-conversation-state

CREATE TABLE conversation_states (
    state_key       UUID         PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    tenant_key      UUID         NOT NULL REFERENCES tenants (tenant_key),
    user_id         VARCHAR(50)  NOT NULL,           -- phone number of the user
    workflow_key    UUID         NOT NULL REFERENCES workflows (workflow_key) ON DELETE CASCADE,
    current_node_key UUID        NOT NULL REFERENCES workflow_nodes (node_key) ON DELETE CASCADE,
    variables       TEXT         NOT NULL DEFAULT '{}',  -- JSON: ExecutionContext.variables snapshot
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- One active state per user per workflow
CREATE UNIQUE INDEX idx_conv_state_user_workflow
    ON conversation_states (tenant_key, user_id, workflow_key);

CREATE INDEX idx_conv_state_tenant_user
    ON conversation_states (tenant_key, user_id);
