ALTER TABLE analytics_management
DROP COLUMN return_date;

ALTER TABLE analytics_management
    ADD return_date TIMESTAMP WITHOUT TIME ZONE;