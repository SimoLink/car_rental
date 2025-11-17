CREATE SEQUENCE IF NOT EXISTS payment_management_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE payment_management (
                                id BIGINT NOT NULL DEFAULT nextval('payment_management_seq'),
                                reservation_id BIGINT NOT NULL,
                                paypal_order_id VARCHAR(255),
                                status VARCHAR(20) NOT NULL CHECK (status IN (
                                                                              'CREATED','IN_PROGRESS', 'FAILED', 'CANCELED', 'PAID'
                                    )),
                                user_id VARCHAR(255) NOT NULL,
                                car_model VARCHAR(100) NOT NULL,
                                amount NUMERIC(10, 2) NOT NULL,
                                currency VARCHAR(10) NOT NULL,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT payment_management_pk PRIMARY KEY (id, reservation_id)
);


