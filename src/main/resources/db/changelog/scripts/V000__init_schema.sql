--liquibase formatted sql

--changeset crdev:V000-init-schema
CREATE SCHEMA IF NOT EXISTS whatsapp_gateway;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp" SCHEMA public;
