CREATE SEQUENCE IF NOT EXISTS outbox_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE users_outbox_events
(
    id        BIGINT       NOT NULL,
    user_id   VARCHAR(255) NOT NULL,
    user_name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users_outbox_events PRIMARY KEY (id)
);