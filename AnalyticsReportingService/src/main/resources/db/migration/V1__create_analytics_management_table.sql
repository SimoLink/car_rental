CREATE SEQUENCE IF NOT EXISTS analytics_management_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE analytics_management
(
    id                BIGINT       NOT NULL,
    reservation_id    BIGINT       NOT NULL,
    status            VARCHAR(255) NOT NULL,
    user_id           VARCHAR(255),
    brand             VARCHAR(255),
    car_model         VARCHAR(255),
    model_year        INTEGER,
    segment           VARCHAR(255),
    num_doors         INTEGER,
    seating_capacity  INTEGER,
    luggage_capacity  INTEGER,
    category          VARCHAR(255),
    engine_type       VARCHAR(255),
    transmission_type VARCHAR(255),
    cost_per_day      DOUBLE PRECISION,
    vin               VARCHAR(255),
    start_date        TIMESTAMP WITHOUT TIME ZONE,
    end_date          TIMESTAMP WITHOUT TIME ZONE,
    return_date       date,
    total_price       DOUBLE PRECISION,
    changed_car       BOOLEAN,
    CONSTRAINT pk_analytics_management PRIMARY KEY (id)
);

ALTER TABLE analytics_management
    ADD CONSTRAINT uc_analytics_management_reservation UNIQUE (reservation_id);