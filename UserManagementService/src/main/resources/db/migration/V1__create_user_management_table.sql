
CREATE SEQUENCE IF NOT EXISTS user_management_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE user_management (
                                 id BIGINT NOT NULL PRIMARY KEY DEFAULT nextval('user_management_seq'),
                                 name VARCHAR(100) NOT NULL,
                                 email VARCHAR(100) NOT NULL UNIQUE,
                                 phone_number VARCHAR(20) NOT NULL,
                                 address VARCHAR(255) NOT NULL,
                                 date_of_birth VARCHAR(10) NOT NULL,
                                 role VARCHAR(50) NOT NULL,
                                 reliability_score INTEGER,
                                 preferences VARCHAR(255)
);

CREATE INDEX idx_user_email ON user_management (email);

CREATE INDEX idx_user_role ON user_management (role);