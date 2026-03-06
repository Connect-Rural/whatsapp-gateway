--liquibase formatted sql

--changeset crdev:V004-drop-api-key
DROP INDEX IF EXISTS idx_tenants_api_key;
ALTER TABLE tenants DROP COLUMN IF EXISTS api_key;
