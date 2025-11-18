INSERT INTO tracking_records (tracking_id, reservation_id, vehicle_id, latitude, longitude, timestamp_)
VALUES
    -- Trip 1: Turin to Lake Maggiore (Reservation 701, Vehicle 51)
    (1, 701, 51, '45.0703', '7.6869', NOW() - INTERVAL '1 day 20 hours'), -- Turin Center
    (51, 701, 51, '45.1500', '7.9000', NOW() - INTERVAL '1 day 19 hours'), -- Chivasso area
    (101, 701, 51, '45.3200', '8.4200', NOW() - INTERVAL '1 day 18 hours'), -- Vercelli
    (151, 701, 51, '45.4400', '8.6200', NOW() - INTERVAL '1 day 17 hours'), -- Novara
    (201, 701, 51, '45.5500', '8.6000', NOW() - INTERVAL '1 day 16 hours'), -- Oleggio
    (251, 701, 51, '45.7000', '8.5500', NOW() - INTERVAL '1 day 12 hours'), -- Arona
    (301, 701, 51, '45.8000', '8.5000', NOW() - INTERVAL '20 hours'),       -- Stresa
    (351, 701, 51, '45.8500', '8.4500', NOW() - INTERVAL '15 hours'),       -- Baveno
    (401, 701, 51, '45.9200', '8.5500', NOW() - INTERVAL '5 hours'),        -- Verbania
    (451, 701, 51, '45.9500', '8.6000', NOW() - INTERVAL '10 minutes'),     -- Cannobio direction

    -- Trip 2: Langhe and Cuneo (Reservation 751, Vehicle 301)
    (501, 751, 301, '44.6960', '8.0300', NOW() - INTERVAL '23 hours'),      -- Alba
    (551, 751, 301, '44.6300', '7.9400', NOW() - INTERVAL '22 hours'),      -- Barolo
    (601, 751, 301, '44.5500', '7.9000', NOW() - INTERVAL '20 hours'),      -- Dogliani
    (651, 751, 301, '44.3900', '7.8200', NOW() - INTERVAL '15 hours'),      -- Mondovì
    (701, 751, 301, '44.3800', '7.5500', NOW() - INTERVAL '10 hours'),      -- Cuneo Center
    (751, 751, 301, '44.3000', '7.4800', NOW() - INTERVAL '5 hours'),       -- Borgo San Dalmazzo
    (801, 751, 301, '44.2500', '7.4000', NOW() - INTERVAL '30 minutes'),    -- Valdieri

    -- Trip 3: Alessandria/Asti Logistics (Reservation 801, Vehicle 401)
    (851, 801, 401, '44.9100', '8.6100', NOW() - INTERVAL '4 days'),        -- Alessandria
    (901, 801, 401, '44.9300', '8.5500', NOW() - INTERVAL '3 days 12 hours'),
    (951, 801, 401, '44.9000', '8.2000', NOW() - INTERVAL '3 days'),        -- Asti
    (1001, 801, 401, '44.8500', '8.1000', NOW() - INTERVAL '2 days 10 hours'),
    (1051, 801, 401, '44.7500', '8.0500', NOW() - INTERVAL '2 days'),       -- Nizza Monferrato
    (1101, 801, 401, '44.7000', '8.3000', NOW() - INTERVAL '1 day'),        -- Acqui Terme
    (1151, 801, 401, '44.6800', '8.5000', NOW() - INTERVAL '12 hours'),     -- Ovada
    (1201, 801, 401, '44.9100', '8.6100', NOW() - INTERVAL '1 hour'),       -- Back to Alessandria

    -- Trip 4: Biella / Ivrea (Reservation 851, Vehicle 601)
    (1251, 851, 601, '45.4600', '7.8700', NOW() - INTERVAL '2 hours 50 minutes'), -- Ivrea
    (1301, 851, 601, '45.5000', '7.9500', NOW() - INTERVAL '2 hours 30 minutes'),
    (1351, 851, 601, '45.5600', '8.0500', NOW() - INTERVAL '2 hours'),      -- Biella
    (1401, 851, 601, '45.6000', '8.1000', NOW() - INTERVAL '1 hour 30 minutes'),
    (1451, 851, 601, '45.6400', '8.0000', NOW() - INTERVAL '1 hour'),       -- Oropa Sanctuary
    (1501, 851, 601, '45.6500', '7.9800', NOW() - INTERVAL '5 minutes'),

    -- Trip 5: Susa Valley / Mountains (Reservation 901, Vehicle 801)
    (1551, 901, 801, '45.0700', '7.5000', NOW() - INTERVAL '20 hours'),     -- Rivoli
    (1601, 901, 801, '45.1100', '7.3500', NOW() - INTERVAL '18 hours'),     -- Avigliana
    (1651, 901, 801, '45.1300', '7.0500', NOW() - INTERVAL '16 hours'),     -- Susa
    (1701, 901, 801, '45.0800', '6.9000', NOW() - INTERVAL '12 hours'),     -- Bardonecchia
    (1751, 901, 801, '44.9600', '6.8800', NOW() - INTERVAL '6 hours'),      -- Sauze d'Oulx
    (1801, 901, 801, '44.9500', '6.8000', NOW() - INTERVAL '1 hour'),       -- Sestriere

    -- Trip 6: Canavese Loop (Reservation 951, Vehicle 901)
    (1851, 951, 901, '45.1500', '7.7000', NOW() - INTERVAL '1 day 12 hours'), -- Settimo Torinese
    (1901, 951, 901, '45.2500', '7.7500', NOW() - INTERVAL '1 day 10 hours'), -- Feletto
    (1951, 951, 901, '45.3500', '7.6500', NOW() - INTERVAL '1 day 5 hours'),  -- Cuorgnè
    (2001, 951, 901, '45.4500', '7.6000', NOW() - INTERVAL '20 hours'),       -- Ceresole Reale
    (2051, 951, 901, '45.3000', '7.5500', NOW() - INTERVAL '10 hours'),       -- Lanzo Torinese
    (2101, 951, 901, '45.2000', '7.6000', NOW() - INTERVAL '2 hours'),        -- Venaria Reale

    -- Trip 7: Airport Loop (Reservation 1001, Vehicle 1051)
    (2151, 1001, 1051, '45.0500', '7.6600', NOW() - INTERVAL '10 hours'),   -- Turin City
    (2201, 1001, 1051, '45.1800', '7.6400', NOW() - INTERVAL '9 hours'),    -- Caselle Airport
    (2251, 1001, 1051, '45.1500', '7.6000', NOW() - INTERVAL '8 hours 30 minutes'),
    (2301, 1001, 1051, '45.1000', '7.6800', NOW() - INTERVAL '8 hours'),    -- Back to Turin

    -- Trip 8: Monferrato (Reservation 601, Vehicle 701)
    (2351, 601, 701, '45.1300', '8.4500', NOW() - INTERVAL '14 days 5 hours'), -- Casale Monferrato
    (2401, 601, 701, '45.1000', '8.4000', NOW() - INTERVAL '14 days 4 hours'),
    (2451, 601, 701, '45.0500', '8.3000', NOW() - INTERVAL '14 days 2 hours'), -- Moncalvo
    (2501, 601, 701, '45.0200', '8.2500', NOW() - INTERVAL '14 days 1 hour'),
    (2551, 601, 701, '45.0000', '8.2000', NOW() - INTERVAL '14 days 30 minutes'); -- Near Asti

SELECT setval('tracking_seq', 2601, false);