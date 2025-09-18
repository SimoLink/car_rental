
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

-- user_management
INSERT INTO user_management (id, name, email, phone_number, address, date_of_birth, role, reliability_score, preferences)
VALUES
    (101, 'John Doe', 'john.doe@example.com', '1234567890', '123 Main St, Springfield', '1990-01-01', 'CUSTOMER', 85, 'eco-friendly'),
    (102, 'Jane Smith', 'jane.smith@example.com', '0987654321', '456 Elm St, Shelbyville', '1985-05-15', 'STAFF', NULL, NULL),
    (103, 'Alice Johnson', 'alice.johnson@example.com', '1122334455', '789 Oak St, Capital City', '1992-07-20', 'FLEET_MANAGER', NULL, NULL),
    (104, 'Bob Brown', 'bob.brown@example.com', '6677889900', '321 Pine St, Ogdenville', '1988-03-10', 'CUSTOMER', 45, 'hybrid'),
    (105, 'Charlie White', 'charlie.white@example.com', '5566778899', '654 Maple St, North Haverbrook', '1995-12-25', 'CUSTOMER', 90, 'electric');