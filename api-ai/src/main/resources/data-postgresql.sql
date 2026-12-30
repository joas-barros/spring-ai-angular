INSERT INTO flight_reservations (reservation_id, flight_number, passenger_name, passenger_email,
                                 departure_airport, arrival_airport, departure_at, seat_number, flight_class, status)
VALUES
    ('FR-A1B2C3D4', 'SF101', 'Maria Souza',  'maria@example.com', 'FOR', 'GRU', CURRENT_DATE + INTERVAL '10 days 8 hours',  '12A', 'ECONOMY',         'CONFIRMED'),
    ('FR-B2C3D4E5', 'SF202', 'Maria Souza',  'maria@example.com', 'GRU', 'FOR', CURRENT_DATE + INTERVAL '17 days 19 hours', '14C', 'ECONOMY',         'CONFIRMED'),
    ('FR-C3D4E5F6', 'SF305', 'Pedro Lima',   'pedro@example.com', 'NAT', 'BSB', CURRENT_DATE + INTERVAL '3 days 6 hours',   '3F',  'BUSINESS',        'CHECKED_IN'),
    ('FR-D4E5F6A7', 'SF410', 'Ana Oliveira', 'ana@example.com',   'REC', 'LIS', CURRENT_DATE + INTERVAL '45 days 22 hours', '21D', 'PREMIUM_ECONOMY', 'PENDING'),
    ('FR-E5F6A7B8', 'SF101', 'João Castro',  'joao@example.com',  'FOR', 'GRU', CURRENT_DATE - INTERVAL '20 days',          '9B',  'ECONOMY',         'COMPLETED'),
    ('FR-F6A7B8C9', 'SF512', 'Pedro Lima',   'pedro@example.com', 'BSB', 'NAT', CURRENT_DATE + INTERVAL '8 days 15 hours',  '5A',  'BUSINESS',        'CANCELLED')
    ON CONFLICT (reservation_id) DO NOTHING;