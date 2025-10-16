CREATE SEQUENCE IF NOT EXISTS tracking_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE tracking_records
(
    tracking_id   BIGINT NOT NULL,
    reservation_id BIGINT NOT NULL,
    vehicle_id    BIGINT NOT NULL,
    latitude        VARCHAR(255),
    longitude      VARCHAR(255),
    timestamp_    TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_tracking_records PRIMARY KEY (tracking_id)
);