INSERT INTO analytics_management (id, reservation_id, status, user_id, brand, car_model, model_year, segment, category, engine_type, transmission_type, cost_per_day, vin, start_date, end_date, return_date, total_price, changed_car, air_conditioning, bluetooth, radio, usb, km_driven)
VALUES
-- PAST MONTHS (COMPLETED) -> USED
(1, 1, 'USED', 'u1', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY001', NOW() - INTERVAL '6 months', NOW() - INTERVAL '6 months' + INTERVAL '5 days', NOW() - INTERVAL '6 months' + INTERVAL '5 days', 225.00, false, true, true, true, true, 450),
(51, 51, 'USED', 'u2', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT001', NOW() - INTERVAL '6 months', NOW() - INTERVAL '6 months' + INTERVAL '2 days', NOW() - INTERVAL '6 months' + INTERVAL '2 days', 70.00, false, true, true, true, true, 80),
(101, 101, 'USED', 'u3', 'BMW', 'X5', 2023, 'J-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 120.00, 'VINBMW001', NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months' + INTERVAL '10 days', NOW() - INTERVAL '5 months' + INTERVAL '10 days', 1200.00, true, true, true, true, true, 890),
(151, 151, 'USED', 'u4', 'Porsche', '911 Carrera', 2024, 'S-Segment', 'Sport', 'PETROL', 'AUTOMATIC', 250.00, 'VINPOR001', NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months' + INTERVAL '3 days', NOW() - INTERVAL '5 months' + INTERVAL '3 days', 750.00, false, true, true, true, true, 350),
(201, 201, 'USED', 'u5', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY002', NOW() - INTERVAL '4 months', NOW() - INTERVAL '4 months' + INTERVAL '7 days', NOW() - INTERVAL '4 months' + INTERVAL '7 days', 315.00, false, true, true, true, true, 600),
(251, 251, 'USED', 'u6', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY003', NOW() - INTERVAL '4 months', NOW() - INTERVAL '4 months' + INTERVAL '1 day', NOW() - INTERVAL '4 months' + INTERVAL '1 day', 45.00, false, true, true, true, true, 40),
(301, 301, 'USED', 'u7', 'Ford', 'Transit', 2022, 'M-Segment', 'Van', 'DIESEL', 'MANUAL', 90.00, 'VINFORD001', NOW() - INTERVAL '3 months', NOW() - INTERVAL '3 months' + INTERVAL '15 days', NOW() - INTERVAL '3 months' + INTERVAL '15 days', 1350.00, false, true, true, true, true, 1500),
(351, 351, 'USED', 'u8', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT001', NOW() - INTERVAL '3 months', NOW() - INTERVAL '3 months' + INTERVAL '4 days', NOW() - INTERVAL '3 months' + INTERVAL '4 days', 140.00, false, true, true, true, true, 120),
(401, 401, 'USED', 'u9', 'Tesla', 'Model 3', 2023, 'D-Segment', 'Premium', 'ELECTRIC', 'AUTOMATIC', 110.00, 'VINTES001', NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '5 days', NOW() - INTERVAL '2 months' + INTERVAL '5 days', 550.00, false, true, true, true, true, 410),
(451, 451, 'USED', 'u10', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY001', NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '2 days', NOW() - INTERVAL '2 months' + INTERVAL '2 days', 90.00, false, true, true, true, true, 150),
(501, 501, 'USED', 'u11', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT003', NOW() - INTERVAL '1 month', NOW() - INTERVAL '1 month' + INTERVAL '3 days', NOW() - INTERVAL '1 month' + INTERVAL '3 days', 105.00, false, true, true, true, true, 95),
(551, 551, 'USED', 'u12', 'Mercedes', 'C-Class', 2024, 'D-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 130.00, 'VINMERC001', NOW() - INTERVAL '1 month', NOW() - INTERVAL '1 month' + INTERVAL '5 days', NOW() - INTERVAL '1 month' + INTERVAL '5 days', 650.00, false, true, true, true, true, 580),
(601, 601, 'USED', 'u13', 'Volkswagen', 'Golf', 2022, 'C-Segment', 'Standard', 'PETROL', 'MANUAL', 50.00, 'VINGOLF001', NOW() - INTERVAL '15 days', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days', 250.00, true, true, true, true, true, 400),
(651, 651, 'USED', 'u14', 'Hyundai', 'Tucson', 2023, 'J-Segment', 'SUV', 'HYBRID', 'AUTOMATIC', 75.00, 'VINHYU001', NOW() - INTERVAL '10 days', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days', 150.00, false, true, true, true, true, 180),

-- CURRENTLY ACTIVE (IN_USE) -> USED
(701, 701, 'USED', 'u15', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY002', NOW() - INTERVAL '2 days', NOW() + INTERVAL '3 days', NULL, 225.00, false, true, true, true, true, 210),
(751, 751, 'USED', 'u16', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT002', NOW() - INTERVAL '1 day', NOW() + INTERVAL '1 day', NULL, 70.00, false, true, true, true, true, 55),
(801, 801, 'USED', 'u17', 'Ford', 'Transit', 2022, 'M-Segment', 'Van', 'DIESEL', 'MANUAL', 90.00, 'VINFORD001', NOW() - INTERVAL '5 days', NOW() + INTERVAL '10 days', NULL, 1350.00, false, true, true, true, true, 800),
(851, 851, 'USED', 'u18', 'Tesla', 'Model 3', 2023, 'D-Segment', 'Premium', 'ELECTRIC', 'AUTOMATIC', 110.00, 'VINTES001', NOW() - INTERVAL '3 hours', NOW() + INTERVAL '4 days', NULL, 440.00, false, true, true, true, true, 30),
(901, 901, 'USED', 'u19', 'Jeep', 'Wrangler', 2023, 'J-Segment', 'SUV', 'PETROL', 'AUTOMATIC', 100.00, 'VINJEEP001', NOW() - INTERVAL '1 day', NOW() + INTERVAL '6 days', NULL, 700.00, false, true, true, true, true, 120),
(951, 951, 'USED', 'u20', 'Mercedes', 'C-Class', 2024, 'D-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 130.00, 'VINMERC002', NOW() - INTERVAL '2 days', NOW() + INTERVAL '2 days', NULL, 520.00, false, true, true, true, true, 300),
(1001, 1001, 'USED', 'u21', 'Hyundai', 'Tucson', 2023, 'J-Segment', 'SUV', 'HYBRID', 'AUTOMATIC', 75.00, 'VINHYU003', NOW() - INTERVAL '12 hours', NOW() + INTERVAL '24 hours', NULL, 112.50, false, true, true, true, true, 85),

-- FUTURE (CONFIRMED) -> BOOKED
(1051, 1051, 'BOOKED', 'u22', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY001', NOW() + INTERVAL '2 days', NOW() + INTERVAL '5 days', NULL, 135.00, false, true, true, true, true, 0),
(1101, 1101, 'BOOKED', 'u23', 'BMW', 'X5', 2023, 'J-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 120.00, 'VINBMW001', NOW() + INTERVAL '3 days', NOW() + INTERVAL '7 days', NULL, 480.00, false, true, true, true, true, 0),
(1151, 1151, 'BOOKED', 'u24', 'BMW', 'X5', 2023, 'J-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 120.00, 'VINBMW002', NOW() + INTERVAL '5 days', NOW() + INTERVAL '6 days', NULL, 120.00, false, true, true, true, true, 0),
(1201, 1201, 'BOOKED', 'u25', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT001', NOW() + INTERVAL '7 days', NOW() + INTERVAL '14 days', NULL, 245.00, false, true, true, true, true, 0),
(1251, 1251, 'BOOKED', 'u26', 'Porsche', '911 Carrera', 2024, 'S-Segment', 'Sport', 'PETROL', 'AUTOMATIC', 250.00, 'VINPOR001', NOW() + INTERVAL '10 days', NOW() + INTERVAL '12 days', NULL, 500.00, false, true, true, true, true, 0),
(1301, 1301, 'BOOKED', 'u27', 'Porsche', '911 Carrera', 2024, 'S-Segment', 'Sport', 'PETROL', 'AUTOMATIC', 250.00, 'VINPOR002', NOW() + INTERVAL '15 days', NOW() + INTERVAL '20 days', NULL, 1250.00, false, true, true, true, true, 0),
(1351, 1351, 'BOOKED', 'u28', 'Volkswagen', 'Golf', 2022, 'C-Segment', 'Standard', 'PETROL', 'MANUAL', 50.00, 'VINGOLF001', NOW() + INTERVAL '20 days', NOW() + INTERVAL '22 days', NULL, 100.00, false, true, true, true, true, 0),

-- FUNNEL DROPS (PENDING/PAYMENT) -> CANCELED
(1401, 1401, 'CANCELED', 'u29', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY003', NOW() + INTERVAL '1 hour', NOW() + INTERVAL '2 days', NULL, 90.00, false, true, true, true, true, 0),
(1451, 1451, 'CANCELED', 'u30', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINFIAT003', NOW() + INTERVAL '2 hours', NOW() + INTERVAL '3 days', NULL, 105.00, false, true, true, true, true, 0),
(1501, 1501, 'CANCELED', 'u31', 'Tesla', 'Model 3', 2023, 'D-Segment', 'Premium', 'ELECTRIC', 'AUTOMATIC', 110.00, 'VINTES002', NOW() + INTERVAL '1 day', NOW() + INTERVAL '4 days', NULL, 330.00, false, true, true, true, true, 0),
(1551, 1551, 'CANCELED', 'u32', 'Mercedes', 'C-Class', 2024, 'D-Segment', 'Luxury', 'DIESEL', 'AUTOMATIC', 130.00, 'VINMERC001', NOW() + INTERVAL '1 day', NOW() + INTERVAL '2 days', NULL, 130.00, false, true, true, true, true, 0),

-- Customer 1 (Mario Rossi)
-- Res 1601: Toyota Corolla (Veh 1) - Completed -> USED
(1601, 1601, 'USED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY001', NOW() - INTERVAL '8 months', NOW() - INTERVAL '8 months' + INTERVAL '5 days', NOW() - INTERVAL '8 months' + INTERVAL '5 days', 225.00, false, true, true, true, true, 410),

-- Res 1651: Fiat 500e (Veh 101) - Completed -> USED
(1651, 1651, 'USED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc', 'Fiat', '500e', 2024, 'A-Segment', 'City', 'ELECTRIC', 'AUTOMATIC', 35.00, 'VINBMWX001', NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '3 days', NOW() - INTERVAL '2 months' + INTERVAL '3 days', 105.00, false, true, true, true, true, 150),

-- Res 1701: Porsche 911 (Veh 201) - Confirmed -> BOOKED
(1701, 1701, 'BOOKED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc', 'Porsche', '911 Carrera', 2024, 'S-Segment', 'Sport', 'PETROL', 'AUTOMATIC', 250.00, 'VINPOR001', NOW() + INTERVAL '10 days', NOW() + INTERVAL '15 days', NULL, 1250.00, false, true, true, true, true, 0),

-- Res 1751: Tesla Model 3 (Veh 251) - Pending -> CANCELED
(1751, 1751, 'CANCELED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc', 'Tesla', 'Model 3', 2023, 'D-Segment', 'Premium', 'ELECTRIC', 'AUTOMATIC', 110.00, 'VINFIAT001', NOW() + INTERVAL '1 day', NOW() + INTERVAL '4 days', NULL, 330.00, false, true, true, true, true, 0),


-- Customer 2 (Luigi Verdi)
-- Res 1801: Toyota Corolla (Veh 51) - Completed -> USED
(1801, 1801, 'USED', '470bb185-5d9d-4c83-804c-607e1164aa02', 'Toyota', 'Corolla', 2024, 'C-Segment', 'Economy', 'HYBRID', 'AUTOMATIC', 45.00, 'VINTOY002', NOW() - INTERVAL '1 year', NOW() - INTERVAL '1 year' + INTERVAL '7 days', NOW() - INTERVAL '1 year' + INTERVAL '7 days', 315.00, false, true, true, true, true, 650),

-- Res 1851: Jeep Wrangler (Veh 351) - Completed -> USED
(1851, 1851, 'USED', '470bb185-5d9d-4c83-804c-607e1164aa02', 'Jeep', 'Wrangler', 2023, 'J-Segment', 'SUV', 'PETROL', 'AUTOMATIC', 100.00, 'VINFIAT001', NOW() - INTERVAL '3 weeks', NOW() - INTERVAL '3 weeks' + INTERVAL '2 days', NOW() - INTERVAL '3 weeks' + INTERVAL '2 days', 200.00, false, true, true, true, true, 210),

-- Res 1901: Hyundai Tucson (Veh 451) - Confirmed -> BOOKED
(1901, 1901, 'BOOKED', '470bb185-5d9d-4c83-804c-607e1164aa02', 'Hyundai', 'Tucson', 2023, 'J-Segment', 'SUV', 'HYBRID', 'AUTOMATIC', 75.00, 'VINHYU001', NOW() + INTERVAL '20 days', NOW() + INTERVAL '25 days', NULL, 375.00, false, true, true, true, true, 0),

-- Res 1951: Ford Transit (Veh 151) - Payment Progress -> CANCELED
(1951, 1951, 'CANCELED', '470bb185-5d9d-4c83-804c-607e1164aa02', 'Ford', 'Transit', 2022, 'M-Segment', 'Van', 'DIESEL', 'MANUAL', 90.00, 'VINBMW001', NOW() + INTERVAL '2 hours', NOW() + INTERVAL '5 days', NULL, 450.00, false, true, true, true, true, 0);

SELECT setval('analytics_management_seq', 2001, false);