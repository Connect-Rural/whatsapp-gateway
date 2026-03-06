--liquibase formatted sql

--changeset crdev:V001-create-users
CREATE TABLE users (
    user_key    UUID PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    username    VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_username ON users (username);
