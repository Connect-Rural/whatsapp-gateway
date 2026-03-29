--liquibase formatted sql

--changeset crdev:V006-create-automation

CREATE TABLE workflows (
    workflow_key  UUID         PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    tenant_key    UUID         NOT NULL REFERENCES tenants (tenant_key),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_workflows_tenant_key    ON workflows (tenant_key);
CREATE INDEX idx_workflows_tenant_active ON workflows (tenant_key, active);

-- ---------------------------------------------------------------

CREATE TABLE workflow_nodes (
    node_key      UUID        PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    workflow_key  UUID        NOT NULL REFERENCES workflows (workflow_key) ON DELETE CASCADE,
    type          VARCHAR(20) NOT NULL,   -- TRIGGER | CONDITION | ACTION
    config        TEXT                    -- JSON config specific to node type
);

CREATE INDEX idx_workflow_nodes_workflow_key ON workflow_nodes (workflow_key);
CREATE INDEX idx_workflow_nodes_type         ON workflow_nodes (workflow_key, type);

-- ---------------------------------------------------------------

CREATE TABLE workflow_edges (
    edge_key          UUID    PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    source_node_key   UUID    NOT NULL REFERENCES workflow_nodes (node_key) ON DELETE CASCADE,
    target_node_key   UUID    NOT NULL REFERENCES workflow_nodes (node_key) ON DELETE CASCADE,
    condition_value   BOOLEAN             -- NULL = unconditional, TRUE/FALSE = branch selector
);

CREATE INDEX idx_workflow_edges_source ON workflow_edges (source_node_key);
