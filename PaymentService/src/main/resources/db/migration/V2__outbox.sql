CREATE SEQUENCE IF NOT EXISTS outbox_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE payment_outbox_events (
                                           id BIGINT PRIMARY KEY DEFAULT nextval('outbox_id_seq'),
                                           aggregate_type TEXT NOT NULL,
                                           aggregate_id TEXT NOT NULL,
                                           type TEXT NOT NULL,
                                           payload TEXT NOT NULL,
                                           created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
                                           processed BOOLEAN DEFAULT FALSE
);