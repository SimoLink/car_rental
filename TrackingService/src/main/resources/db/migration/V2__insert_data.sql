INSERT INTO tracking_records (tracking_id, reservation_id, vehicle_id, latitude, longitude, timestamp_)
VALUES
    (1, 701, 51, '45.0703', '7.6869', NOW() - INTERVAL '1 day 20 hours'),
    (51, 701, 51, '45.1300', '7.9500', NOW() - INTERVAL '1 day 19 hours'),
    (101, 701, 51, '45.2456', '8.4231', NOW() - INTERVAL '1 day 18 hours'),
    (151, 701, 51, '45.3500', '8.8000', NOW() - INTERVAL '1 day 17 hours'),
    (201, 701, 51, '45.4642', '9.1900', NOW() - INTERVAL '1 day 16 hours'),
    (251, 701, 51, '45.4773', '9.1815', NOW() - INTERVAL '1 day 12 hours'),
    (301, 701, 51, '45.4800', '9.2000', NOW() - INTERVAL '20 hours'),
    (351, 701, 51, '46.0200', '9.2500', NOW() - INTERVAL '15 hours'),
    (401, 701, 51, '46.0500', '9.2600', NOW() - INTERVAL '5 hours'),
    (451, 701, 51, '46.0550', '9.2650', NOW() - INTERVAL '10 minutes'),

    (501, 751, 301, '41.9028', '12.4964', NOW() - INTERVAL '23 hours'),
    (551, 751, 301, '41.8902', '12.4922', NOW() - INTERVAL '22 hours'),
    (601, 751, 301, '41.8950', '12.4800', NOW() - INTERVAL '20 hours'),
    (651, 751, 301, '41.9009', '12.4833', NOW() - INTERVAL '15 hours'),
    (701, 751, 301, '41.9100', '12.5000', NOW() - INTERVAL '10 hours'),
    (751, 751, 301, '41.9200', '12.5100', NOW() - INTERVAL '5 hours'),
    (801, 751, 301, '41.9250', '12.5200', NOW() - INTERVAL '30 minutes'),

    (851, 801, 401, '45.4408', '10.9916', NOW() - INTERVAL '4 days'),
    (901, 801, 401, '45.4500', '11.0000', NOW() - INTERVAL '3 days 12 hours'),
    (951, 801, 401, '45.4300', '12.3155', NOW() - INTERVAL '3 days'),
    (1001, 801, 401, '45.4900', '12.2500', NOW() - INTERVAL '2 days 10 hours'),
    (1051, 801, 401, '45.6500', '12.2000', NOW() - INTERVAL '2 days'),
    (1101, 801, 401, '45.8000', '12.1000', NOW() - INTERVAL '1 day'),
    (1151, 801, 401, '46.0000', '12.0000', NOW() - INTERVAL '12 hours'),
    (1201, 801, 401, '46.2000', '11.8000', NOW() - INTERVAL '1 hour'),

    (1251, 851, 601, '43.7696', '11.2558', NOW() - INTERVAL '2 hours 50 minutes'),
    (1301, 851, 601, '43.7710', '11.2480', NOW() - INTERVAL '2 hours 30 minutes'),
    (1351, 851, 601, '43.7800', '11.2600', NOW() - INTERVAL '2 hours'),
    (1401, 851, 601, '43.7900', '11.2700', NOW() - INTERVAL '1 hour 30 minutes'),
    (1451, 851, 601, '43.8000', '11.2800', NOW() - INTERVAL '1 hour'),
    (1501, 851, 601, '43.8100', '11.2900', NOW() - INTERVAL '5 minutes'),

    (1551, 901, 801, '40.8518', '14.2681', NOW() - INTERVAL '20 hours'),
    (1601, 901, 801, '40.8300', '14.2500', NOW() - INTERVAL '18 hours'),
    (1651, 901, 801, '40.7500', '14.4800', NOW() - INTERVAL '16 hours'),
    (1701, 901, 801, '40.6333', '14.6000', NOW() - INTERVAL '12 hours'),
    (1751, 901, 801, '40.6500', '14.6200', NOW() - INTERVAL '6 hours'),
    (1801, 901, 801, '40.7000', '14.5500', NOW() - INTERVAL '1 hour'),

    (1851, 951, 901, '45.0500', '7.6600', NOW() - INTERVAL '1 day 12 hours'),
    (1901, 951, 901, '44.9000', '7.5000', NOW() - INTERVAL '1 day 10 hours'),
    (1951, 951, 901, '44.5000', '7.2000', NOW() - INTERVAL '1 day 5 hours'),
    (2001, 951, 901, '44.3000', '7.4000', NOW() - INTERVAL '20 hours'),
    (2051, 951, 901, '44.1000', '7.6000', NOW() - INTERVAL '10 hours'),
    (2101, 951, 901, '43.9000', '7.8000', NOW() - INTERVAL '2 hours'),

    (2151, 1001, 1051, '41.7999', '12.2462', NOW() - INTERVAL '10 hours'),
    (2201, 1001, 1051, '41.8200', '12.3000', NOW() - INTERVAL '9 hours'),
    (2251, 1001, 1051, '41.8500', '12.3500', NOW() - INTERVAL '8 hours 30 minutes'),
    (2301, 1001, 1051, '41.8800', '12.4000', NOW() - INTERVAL '8 hours'),

    (2351, 601, 701, '44.4949', '11.3426', NOW() - INTERVAL '14 days 5 hours'),
    (2401, 601, 701, '44.4938', '11.3450', NOW() - INTERVAL '14 days 4 hours'),
    (2451, 601, 701, '44.5000', '11.3500', NOW() - INTERVAL '14 days 2 hours'),
    (2501, 601, 701, '44.5200', '11.3600', NOW() - INTERVAL '14 days 1 hour'),
    (2551, 601, 701, '44.5500', '11.3800', NOW() - INTERVAL '14 days 30 minutes');

SELECT setval('tracking_seq', 2601, false);