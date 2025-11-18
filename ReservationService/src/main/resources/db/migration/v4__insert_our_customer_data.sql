INSERT INTO analytics_management (id, reservation_id, status, user_id, brand, car_model, model_year, segment, category, engine_type, transmission_type, cost_per_day, vin, start_date, end_date, return_date, total_price, changed_car, air_conditioning, bluetooth, radio, usb, km_driven)
VALUES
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