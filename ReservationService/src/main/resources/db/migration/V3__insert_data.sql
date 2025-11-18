-- Car Models (IDs 1 to 451, stepping by 50)
INSERT INTO car_models (id, brand, model, model_year, segment, num_doors, seating_capacity, luggage_capacity, category, engine_type, transmission_type, drivetrain, motor_displacement, air_conditioning, cost_per_day)
VALUES
    (1, 'Toyota', 'Corolla', 2024, 'C-Segment', 4, 5, 470, 'Economy', 'HYBRID', 'AUTOMATIC', 'FWD', 1800, true, 45.00),
    (51, 'BMW', 'X5', 2023, 'J-Segment', 5, 5, 650, 'Luxury', 'DIESEL', 'AUTOMATIC', 'AWD', 3000, true, 120.00),
    (101, 'Fiat', '500e', 2024, 'A-Segment', 3, 4, 185, 'City', 'ELECTRIC', 'AUTOMATIC', 'FWD', 0, true, 35.00),
    (151, 'Ford', 'Transit', 2022, 'M-Segment', 4, 9, 1000, 'Van', 'DIESEL', 'MANUAL', 'RWD', 2000, true, 90.00),
    (201, 'Porsche', '911 Carrera', 2024, 'S-Segment', 2, 2, 130, 'Sport', 'PETROL', 'AUTOMATIC', 'RWD', 3000, true, 250.00),
    (251, 'Tesla', 'Model 3', 2023, 'D-Segment', 4, 5, 425, 'Premium', 'ELECTRIC', 'AUTOMATIC', 'AWD', 0, true, 110.00),
    (301, 'Volkswagen', 'Golf', 2022, 'C-Segment', 5, 5, 380, 'Standard', 'PETROL', 'MANUAL', 'FWD', 1500, true, 50.00),
    (351, 'Jeep', 'Wrangler', 2023, 'J-Segment', 4, 5, 550, 'SUV', 'PETROL', 'AUTOMATIC', 'AWD', 2000, true, 100.00),
    (401, 'Mercedes', 'C-Class', 2024, 'D-Segment', 4, 5, 455, 'Luxury', 'DIESEL', 'AUTOMATIC', 'RWD', 2000, true, 130.00),
    (451, 'Hyundai', 'Tucson', 2023, 'J-Segment', 5, 5, 620, 'SUV', 'HYBRID', 'AUTOMATIC', 'FWD', 1600, true, 75.00);

SELECT setval('car_models_seq', 501, false);

-- Car Infotainment Options
INSERT INTO car_infotainment_options (car_model_id, option) VALUES
                                                                (1, 'Apple CarPlay'), (1, 'Android Auto'),
                                                                (51, 'Harman Kardon Sound'), (51, 'Gesture Control'), (51, 'Head-Up Display'),
                                                                (101, 'Uconnect 5'), (101, 'Wireless Charging'),
                                                                (151, 'Navigation System'),
                                                                (201, 'Bose Surround Sound'), (201, 'Track Precision App'),
                                                                (251, '15-inch Touchscreen'), (251, 'Netflix Streaming'), (251, 'Karaoke'),
                                                                (301, 'Digital Cockpit'),
                                                                (351, 'Alpine Premium Audio'), (351, 'Off-Road Pages'),
                                                                (401, 'Burmester 3D Sound'), (401, 'MBUX Augmented Reality'),
                                                                (451, 'Krell Premium Audio');

-- Car Safety Features
INSERT INTO car_safety_features (car_model_id, feature) VALUES
                                                            (1, 'Lane Assist'), (1, 'Pre-Collision System'),
                                                            (51, 'Blind Spot Detection'), (51, '360 Camera'), (51, 'Night Vision'),
                                                            (101, 'Autonomous Emergency Braking'),
                                                            (151, 'Cross Traffic Alert'),
                                                            (201, 'Carbon Ceramic Brakes'), (201, 'Stability Management'),
                                                            (251, 'Autopilot Basic'), (251, 'Sentry Mode'),
                                                            (301, 'Adaptive Cruise Control'),
                                                            (351, 'Roll Stability Control'), (351, 'Hill Descent Control'),
                                                            (401, 'Active Lane Keeping'), (401, 'Traffic Sign Assist'),
                                                            (451, 'Highway Driving Assist');

-- Vehicles (IDs 1 to 1051)
-- Mapped to models logically. Status synced with reservations below.
INSERT INTO vehicles (vehicle_id, license_plate, vin, status, kilometres_travelled, pending_cleaning_or_repairs, car_model_id)
VALUES
-- Model 1 (Toyota)
(1,   'AA001AA', 'VINTOY001', 'AVAILABLE', 15000, false, 1),
(51,  'AA002AB', 'VINTOY002', 'RENTED', 22000, false, 1),
(101, 'AA003AC', 'VINTOY003', 'AVAILABLE', 5000, false, 1),
-- Model 51 (BMW)
(151, 'BB001BA', 'VINBMW001', 'AVAILABLE', 12000, false, 51),
(201, 'BB002BB', 'VINBMW002', 'UNDER_MAINTENANCE', 45000, true, 51),
-- Model 101 (Fiat 500e)
(251, 'CC001CA', 'VINFIAT001', 'AVAILABLE', 8000, false, 101),
(301, 'CC002CB', 'VINFIAT002', 'RENTED', 1200, false, 101),
(351, 'CC003CC', 'VINFIAT003', 'AVAILABLE', 3000, false, 101),
-- Model 151 (Ford Transit)
(401, 'DD001DA', 'VINFORD001', 'RENTED', 60000, false, 151),
(451, 'DD002DB', 'VINFORD002', 'AVAILABLE', 58000, true, 151),
-- Model 201 (Porsche)
(501, 'EE001EA', 'VINPOR001', 'AVAILABLE', 3000, false, 201),
(551, 'EE002EB', 'VINPOR002', 'AVAILABLE', 15000, false, 201),
-- Model 251 (Tesla)
(601, 'FF001FA', 'VINTES001', 'RENTED', 25000, false, 251),
(651, 'FF002FB', 'VINTES002', 'AVAILABLE', 500, false, 251),
-- Model 301 (Golf)
(701, 'GG001GA', 'VINGOLF001', 'AVAILABLE', 32000, false, 301),
(751, 'GG002GB', 'VINGOLF002', 'UNDER_MAINTENANCE', 41000, false, 301),
-- Model 351 (Jeep)
(801, 'HH001HA', 'VINJEEP001', 'RENTED', 18000, false, 351),
-- Model 401 (Mercedes)
(851, 'II001IA', 'VINMERC001', 'AVAILABLE', 5000, false, 401),
(901, 'II002IB', 'VINMERC002', 'RENTED', 9000, false, 401),
-- Model 451 (Tucson)
(951, 'JJ001JA', 'VINHYU001', 'AVAILABLE', 11000, false, 451),
(1001,'JJ002JB', 'VINHYU002', 'AVAILABLE', 13500, false, 451),
(1051,'JJ003JC', 'VINHYU003', 'RENTED', 2000, false, 451);

SELECT setval('vehicles_seq', 1101, false);

-- Reservations (Large dataset for stats)
INSERT INTO reservations (id, start_date, end_date, return_date, vehicle_id, status, user_id)
VALUES
-- PAST MONTHS (COMPLETED) - Good for Revenue Analysis
(1,   NOW() - INTERVAL '6 months', NOW() - INTERVAL '6 months' + INTERVAL '5 days', NOW() - INTERVAL '6 months' + INTERVAL '5 days', 1, 'COMPLETED', 'u1'),
(51,  NOW() - INTERVAL '6 months', NOW() - INTERVAL '6 months' + INTERVAL '2 days', NOW() - INTERVAL '6 months' + INTERVAL '2 days', 251, 'COMPLETED', 'u2'),
(101, NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months' + INTERVAL '10 days', NOW() - INTERVAL '5 months' + INTERVAL '10 days', 151, 'COMPLETED', 'u3'),
(151, NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months' + INTERVAL '3 days', NOW() - INTERVAL '5 months' + INTERVAL '3 days', 501, 'COMPLETED', 'u4'),
(201, NOW() - INTERVAL '4 months', NOW() - INTERVAL '4 months' + INTERVAL '7 days', NOW() - INTERVAL '4 months' + INTERVAL '7 days', 51, 'COMPLETED', 'u5'),
(251, NOW() - INTERVAL '4 months', NOW() - INTERVAL '4 months' + INTERVAL '1 day', NOW() - INTERVAL '4 months' + INTERVAL '1 day', 101, 'COMPLETED', 'u6'),
(301, NOW() - INTERVAL '3 months', NOW() - INTERVAL '3 months' + INTERVAL '15 days', NOW() - INTERVAL '3 months' + INTERVAL '15 days', 401, 'COMPLETED', 'u7'),
(351, NOW() - INTERVAL '3 months', NOW() - INTERVAL '3 months' + INTERVAL '4 days', NOW() - INTERVAL '3 months' + INTERVAL '4 days', 251, 'COMPLETED', 'u8'),
(401, NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '5 days', NOW() - INTERVAL '2 months' + INTERVAL '5 days', 601, 'COMPLETED', 'u9'),
(451, NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '2 days', NOW() - INTERVAL '2 months' + INTERVAL '2 days', 1, 'COMPLETED', 'u10'),
(501, NOW() - INTERVAL '1 month',  NOW() - INTERVAL '1 month' + INTERVAL '3 days', NOW() - INTERVAL '1 month' + INTERVAL '3 days', 351, 'COMPLETED', 'u11'),
(551, NOW() - INTERVAL '1 month',  NOW() - INTERVAL '1 month' + INTERVAL '5 days', NOW() - INTERVAL '1 month' + INTERVAL '5 days', 851, 'COMPLETED', 'u12'),
(601, NOW() - INTERVAL '15 days',  NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days', 701, 'COMPLETED', 'u13'),
(651, NOW() - INTERVAL '10 days',  NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days', 951, 'COMPLETED', 'u14'),

-- CURRENTLY ACTIVE (IN_USE) - Matches 'RENTED' status in vehicles
(701, NOW() - INTERVAL '2 days',   NOW() + INTERVAL '3 days', NULL, 51, 'IN_USE', 'u15'),
(751, NOW() - INTERVAL '1 day',    NOW() + INTERVAL '1 day', NULL, 301, 'IN_USE', 'u16'),
(801, NOW() - INTERVAL '5 days',   NOW() + INTERVAL '10 days', NULL, 401, 'IN_USE', 'u17'),
(851, NOW() - INTERVAL '3 hours',  NOW() + INTERVAL '4 days', NULL, 601, 'IN_USE', 'u18'),
(901, NOW() - INTERVAL '1 day',    NOW() + INTERVAL '6 days', NULL, 801, 'IN_USE', 'u19'),
(951, NOW() - INTERVAL '2 days',   NOW() + INTERVAL '2 days', NULL, 901, 'IN_USE', 'u20'),
(1001,NOW() - INTERVAL '12 hours', NOW() + INTERVAL '24 hours', NULL, 1051, 'IN_USE', 'u21'),

-- FUTURE (CONFIRMED)
(1051, NOW() + INTERVAL '2 days',  NOW() + INTERVAL '5 days', NULL, 1, 'CONFIRMED', 'u22'),
(1101, NOW() + INTERVAL '3 days',  NOW() + INTERVAL '7 days', NULL, 151, 'CONFIRMED', 'u23'),
(1151, NOW() + INTERVAL '5 days',  NOW() + INTERVAL '6 days', NULL, 201, 'CONFIRMED', 'u24'),
(1201, NOW() + INTERVAL '7 days',  NOW() + INTERVAL '14 days', NULL, 251, 'CONFIRMED', 'u25'),
(1251, NOW() + INTERVAL '10 days', NOW() + INTERVAL '12 days', NULL, 501, 'CONFIRMED', 'u26'),
(1301, NOW() + INTERVAL '15 days', NOW() + INTERVAL '20 days', NULL, 551, 'CONFIRMED', 'u27'),
(1351, NOW() + INTERVAL '20 days', NOW() + INTERVAL '22 days', NULL, 701, 'CONFIRMED', 'u28'),

-- FUNNEL DROPS (PENDING/PAYMENT_IN_PROGRESS)
(1401, NOW() + INTERVAL '1 hour',  NOW() + INTERVAL '2 days', NULL, 101, 'PENDING_PAYMENT', 'u29'),
(1451, NOW() + INTERVAL '2 hours', NOW() + INTERVAL '3 days', NULL, 351, 'PENDING_PAYMENT', 'u30'),
(1501, NOW() + INTERVAL '1 day',   NOW() + INTERVAL '4 days', NULL, 651, 'PENDING_PAYMENT', 'u31'),
(1551, NOW() + INTERVAL '1 day',   NOW() + INTERVAL '2 days', NULL, 851, 'PENDING_PAYMENT', 'u32');

SELECT setval('reservations_seq', 1601, false);

-- Maintenance Records
INSERT INTO maintenance_records (maintenance_id, vehicle_id, defect_description, maintenance_description, service_date, end_service_date)
VALUES
-- Completed maintenance
(1, 1, 'Routine Check', 'Standard 15k service', NOW() - INTERVAL '6 months', NOW() - INTERVAL '6 months' + INTERVAL '1 day'),
(51, 151, 'Oil Change', 'Oil filter replaced', NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months' + INTERVAL '1 day'),
(101, 401, 'Tire Rotation', 'Rotated all 4 tires', NOW() - INTERVAL '4 months', NOW() - INTERVAL '4 months' + INTERVAL '2 hours'),
(151, 601, 'Software Update', 'Tesla OS update', NOW() - INTERVAL '3 months', NOW() - INTERVAL '3 months' + INTERVAL '4 hours'),
(201, 701, 'Brake Pads', 'Front pads replaced', NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '1 day'),
(251, 51, 'Scratch Repair', 'Polishing right door', NOW() - INTERVAL '1 month', NOW() - INTERVAL '1 month' + INTERVAL '2 days'),
-- Ongoing maintenance (End date NULL) - matches UNDER_MAINTENANCE status in vehicles
(301, 201, 'Engine Warning Light', 'Diagnostics in progress', NOW() - INTERVAL '2 days', NULL),
(351, 751, 'Clutch Slipping', 'Clutch replacement waiting for parts', NOW() - INTERVAL '5 days', NULL);

SELECT setval('maintenance_records_seq', 401, false);

-- Notes
INSERT INTO notes (content, author, created_at, vehicle_id)
VALUES
    (1,'Vehicle returned with low battery.', 'Charger_Team', NOW() - INTERVAL '2 months', 251),
    (51,'Client loved the autopilot feature.', 'Support', NOW() - INTERVAL '2 months', 601),
    (101,'Small dent on rear bumper, documented.', 'Inspector', NOW() - INTERVAL '4 months', 401),
    (151,'Smells like smoke, deep cleaning required.', 'Cleaning_Crew', NOW() - INTERVAL '1 month', 151),
    (201,'VIP Customer reservation upcoming.', 'Manager', NOW() + INTERVAL '1 day', 501),
    (251,'Tires look worn, scheduled for check.', 'Mechanic', NOW() - INTERVAL '1 week', 701),
    (301,'User forgot sunglasses, placed in lost & found.', 'Staff', NOW() - INTERVAL '3 days', 51),
    (351,'Infotainment system rebooted twice.', 'User_Report', NOW() - INTERVAL '10 days', 851),
    (401,'Carpet stained in the trunk.', 'Cleaning_Crew', NOW() - INTERVAL '5 days', 301),
    (451,'Engine runs perfectly smooth.', 'Mechanic', NOW() - INTERVAL '6 months', 1);

SELECT setval('notes_seq', 501, false);