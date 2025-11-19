INSERT INTO reservations (id, start_date, end_date, return_date, vehicle_id, status, user_id)
VALUES
-- Reservations for Customer 1 (cdb782fe-5955-472d-a40e-6a6e4f89ccbc)
(1601, NOW() - INTERVAL '8 months', NOW() - INTERVAL '8 months' + INTERVAL '5 days', NOW() - INTERVAL '8 months' + INTERVAL '5 days', 1, 'COMPLETED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc'),
(1651, NOW() - INTERVAL '2 months', NOW() - INTERVAL '2 months' + INTERVAL '3 days', NOW() - INTERVAL '2 months' + INTERVAL '3 days', 101, 'COMPLETED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc'),
(1701, NOW() + INTERVAL '10 days',  NOW() + INTERVAL '15 days', NULL, 201, 'CONFIRMED', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc'),
(1751, NOW() + INTERVAL '1 day',    NOW() + INTERVAL '4 days', NULL, 251, 'PENDING_PAYMENT', 'cdb782fe-5955-472d-a40e-6a6e4f89ccbc'),

-- Reservations for Customer 2 (470bb185-5d9d-4c83-804c-607e1164aa02)
(1801, NOW() - INTERVAL '1 year',   NOW() - INTERVAL '1 year' + INTERVAL '7 days', NOW() - INTERVAL '1 year' + INTERVAL '7 days', 51, 'COMPLETED', '470bb185-5d9d-4c83-804c-607e1164aa02'),
(1851, NOW() - INTERVAL '3 weeks',  NOW() - INTERVAL '3 weeks' + INTERVAL '2 days', NOW() - INTERVAL '3 weeks' + INTERVAL '2 days', 351, 'COMPLETED', '470bb185-5d9d-4c83-804c-607e1164aa02'),
(1901, NOW() + INTERVAL '20 days',  NOW() + INTERVAL '25 days', NULL, 451, 'CONFIRMED', '470bb185-5d9d-4c83-804c-607e1164aa02'),
(1951, NOW() + INTERVAL '2 hours',  NOW() + INTERVAL '5 days', NULL, 151, 'PENDING_PAYMENT', '470bb185-5d9d-4c83-804c-607e1164aa02');

SELECT setval('reservations_seq', 2001, false);