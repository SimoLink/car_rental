CREATE SEQUENCE IF NOT EXISTS car_models_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS vehicles_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS reservations_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS maintenance_records_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS notes_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE car_infotainment_options
(
    car_model_id BIGINT NOT NULL,
    option       VARCHAR(255)
);

CREATE TABLE car_models
(
    id                 BIGINT NOT NULL,
    brand              VARCHAR(255),
    model              VARCHAR(255),
    model_year         INTEGER,
    segment            VARCHAR(255),
    num_doors          INTEGER,
    seating_capacity   INTEGER,
    luggage_capacity   INTEGER,
    category           VARCHAR(255),
    engine_type        VARCHAR(255),
    transmission_type  VARCHAR(255),
    drivetrain         VARCHAR(255),
    motor_displacement INTEGER,
    air_conditioning   BOOLEAN,
    cost_per_day       DOUBLE PRECISION,
    CONSTRAINT pk_car_models PRIMARY KEY (id)
);

CREATE TABLE car_safety_features
(
    car_model_id BIGINT NOT NULL,
    feature      VARCHAR(255)
);

CREATE TABLE maintenance_records
(
    maintenance_id          BIGINT NOT NULL,
    vehicle_id              BIGINT,
    defect_description      VARCHAR(255),
    maintenance_description VARCHAR(255),
    service_date            date,
    end_service_date       date,
    CONSTRAINT pk_maintenance_records PRIMARY KEY (maintenance_id)
);

CREATE TABLE notes
(
    id         BIGINT NOT NULL,
    content    VARCHAR(255),
    author     VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE,
    vehicle_id BIGINT                                  NOT NULL,
    CONSTRAINT pk_notes PRIMARY KEY (id)
);

CREATE TABLE reservations
(
    id         BIGINT NOT NULL,
    start_date TIMESTAMP WITHOUT TIME ZONE,
    end_date   TIMESTAMP WITHOUT TIME ZONE,
    vehicle_id BIGINT NOT NULL,
    status     VARCHAR(255),
    user_id    VARCHAR(255) NOT NULL,
    return_date TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_reservations PRIMARY KEY (id)
);

CREATE TABLE vehicles
(
    vehicle_id                  BIGINT       NOT NULL,
    license_plate               VARCHAR(255) NOT NULL,
    vin                         VARCHAR(255) NOT NULL,
    status                      VARCHAR(255),
    kilometres_travelled        INTEGER,
    pending_cleaning_or_repairs BOOLEAN,
    car_model_id                BIGINT       NOT NULL,
    CONSTRAINT pk_vehicles PRIMARY KEY (vehicle_id)
);

ALTER TABLE vehicles
    ADD CONSTRAINT uc_vehicles_license_plate UNIQUE (license_plate);

ALTER TABLE vehicles
    ADD CONSTRAINT uc_vehicles_vin UNIQUE (vin);

ALTER TABLE maintenance_records
    ADD CONSTRAINT FK_MAINTENANCE_RECORDS_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicles (vehicle_id);

ALTER TABLE notes
    ADD CONSTRAINT FK_NOTES_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicles (vehicle_id);

ALTER TABLE reservations
    ADD CONSTRAINT FK_RESERVATIONS_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicles (vehicle_id) ON DELETE CASCADE;

ALTER TABLE vehicles
    ADD CONSTRAINT FK_VEHICLES_ON_CAR_MODEL FOREIGN KEY (car_model_id) REFERENCES car_models (id);

ALTER TABLE car_infotainment_options
    ADD CONSTRAINT fk_car_infotainment_options_on_car_model FOREIGN KEY (car_model_id) REFERENCES car_models (id);

ALTER TABLE car_safety_features
    ADD CONSTRAINT fk_car_safety_features_on_car_model FOREIGN KEY (car_model_id) REFERENCES car_models (id);