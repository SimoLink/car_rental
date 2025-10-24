ALTER TABLE analytics_management
    ADD air_conditioning BOOLEAN;

ALTER TABLE analytics_management
    ADD bluetooth BOOLEAN;

ALTER TABLE analytics_management
    ADD radio BOOLEAN;

ALTER TABLE analytics_management
    ADD usb BOOLEAN;

ALTER TABLE analytics_management
    ALTER COLUMN bluetooth SET NOT NULL;

ALTER TABLE analytics_management
    ALTER COLUMN radio SET NOT NULL;

ALTER TABLE analytics_management
    ALTER COLUMN usb SET NOT NULL;

ALTER TABLE analytics_management
DROP
COLUMN luggage_capacity;

ALTER TABLE analytics_management
DROP
COLUMN num_doors;

ALTER TABLE analytics_management
DROP
COLUMN seating_capacity;