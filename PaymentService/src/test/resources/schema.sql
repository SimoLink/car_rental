DROP TABLE IF EXISTS payment_management CASCADE;
DROP TABLE IF EXISTS reservation_outbox_events;
DROP SEQUENCE IF EXISTS payment_management_seq;
DROP SEQUENCE IF EXISTS outbox_id_seq;

-- Create the sequence for payment_management primary key
CREATE SEQUENCE IF NOT EXISTS payment_management_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE payment_management (
                                    id BIGINT NOT NULL DEFAULT nextval('payment_management_seq'),
                                    reservation_id BIGINT NOT NULL,
                                    paypal_order_id VARCHAR(255),
                                    status VARCHAR(20) NOT NULL CHECK (status IN ('CREATED','IN_PROGRESS', 'FAILED', 'CANCELED', 'PAID')),
                                    car_model VARCHAR(100) NOT NULL,
                                    amount NUMERIC(10, 2) NOT NULL,
                                    currency VARCHAR(10) NOT NULL,
                                    user_id BIGINT NOT NULL, -- Colonna user_id inclusa
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- updated_at è NOT NULL con DEFAULT
                                    CONSTRAINT payment_management_pk PRIMARY KEY (id, reservation_id) -- O (id, reservation_id)
);

-- Create the sequence for the outbox table primary key
CREATE SEQUENCE IF NOT EXISTS outbox_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE reservation_outbox_events (
                                           id BIGINT PRIMARY KEY DEFAULT nextval('outbox_id_seq'),
                                           aggregate_type TEXT NOT NULL,
                                           aggregate_id TEXT NOT NULL,
                                           type TEXT NOT NULL,
                                           payload TEXT NOT NULL,
                                           created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT now(),
                                           processed BOOLEAN DEFAULT FALSE
);

-- Adapted INSERT statements for payment_management table
-- Using UNIQUE tokens for the tests that retrieve by token
-- Omitting 'updated_at' column to let the default value be applied

-- Data for cancel order test - using a unique token
INSERT INTO payment_management (reservation_id, paypal_order_id, status, car_model, amount, currency, user_id, created_at)
VALUES (101, 'cancel-test-token', 'IN_PROGRESS', 'Cancel Car', 120.00, 'USD', 303, CURRENT_TIMESTAMP);

-- Data for capture order test - using a unique token
INSERT INTO payment_management (reservation_id, paypal_order_id, status, car_model, amount, currency, user_id, created_at)
VALUES (789, 'capture-test-token', 'IN_PROGRESS', 'Capture Car', 300.00, 'EUR', 202, CURRENT_TIMESTAMP);

-- Data for get order by token test - using a unique token
INSERT INTO payment_management (reservation_id, paypal_order_id, status, car_model, amount, currency, user_id, created_at)
VALUES (456, 'get-test-token', 'PAID', 'Another Car', 250.00, 'USD', 101, CURRENT_TIMESTAMP);

-- Data for initiate payment order test - paypal_order_id is NULL initially, doesn't interfere with token lookups
-- CORREZIONE: Nomi colonne e ordine valori allineati allo schema
INSERT INTO payment_management (reservation_id, paypal_order_id, status, car_model, amount, currency, user_id, created_at)
VALUES (1, NULL, 'CREATED', 'Test Car Model X', 150.00, 'EUR', 789, CURRENT_TIMESTAMP);