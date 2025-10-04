ALTER TABLE user_management
    ALTER COLUMN address DROP NOT NULL;

ALTER TABLE user_management
ALTER
COLUMN date_of_birth TYPE VARCHAR(255) USING (date_of_birth::VARCHAR(255));

ALTER TABLE user_management
    ALTER COLUMN date_of_birth DROP NOT NULL;

ALTER TABLE user_management
ALTER
COLUMN email TYPE VARCHAR(255) USING (email::VARCHAR(255));

ALTER TABLE user_management
DROP
COLUMN id;

ALTER TABLE user_management
    ADD id VARCHAR(255) NOT NULL PRIMARY KEY;

ALTER TABLE user_management
ALTER
COLUMN name TYPE VARCHAR(255) USING (name::VARCHAR(255));

ALTER TABLE user_management
    ALTER COLUMN name DROP NOT NULL;

ALTER TABLE user_management
ALTER
COLUMN phone_number TYPE VARCHAR(255) USING (phone_number::VARCHAR(255));

ALTER TABLE user_management
    ALTER COLUMN phone_number DROP NOT NULL;

ALTER TABLE user_management
ALTER
COLUMN role TYPE VARCHAR(255) USING (role::VARCHAR(255));