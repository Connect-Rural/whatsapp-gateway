--liquibase formatted sql

--changeset crdev:V005-drop-verify-token
-- verify_token ya no es por tenant; el token global se configura en application.properties
ALTER TABLE tenants DROP COLUMN IF EXISTS verify_token;

--changeset crdev:V005-phone-number-id-unique
-- Cada phone_number_id pertenece a un único tenant
ALTER TABLE tenants ADD CONSTRAINT uq_tenants_phone_number_id UNIQUE (phone_number_id);

--changeset crdev:V005-callback-url-not-null
-- callback_url es obligatorio: el gateway necesita saber a dónde reenviar los eventos
ALTER TABLE tenants ALTER COLUMN callback_url SET NOT NULL;
