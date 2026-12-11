INSERT INTO app_users (username, password, full_name, role) VALUES
    ('admin', '$2a$10$5z5Gy.vVjSOUtO6ksSUVeOE6UI6YqdariEexO.7CYEALIb2nYW.Ne', 'Адміністратор', 'ADMIN'),
    ('olena', '$2a$10$dfE3YhWrwJ4IISmasyUXpuG7FJOi22wJrEfFk1UZZ/0AJ3CZM4d4K', 'Олена Коваль', 'USER'),
    ('petro', '$2a$10$enz1kNpa.2953h17Di1w4OSfjeX5Vg4GEGFOuqKKxWXFs1f4tQRvS', 'Петро Мельник', 'USER')
ON CONFLICT (username) DO NOTHING;

INSERT INTO travel_plans (title, description, start_date, end_date, budget, currency, is_public, owner_id) VALUES
    ('Карпати на вихідні', 'Короткий виїзд у гори: водоспад, підйомник і місцева кухня.',
     '2027-01-15', '2027-01-18', 12000, 'UAH', TRUE, (SELECT id FROM app_users WHERE username = 'olena')),
    ('Одеса влітку', 'Море, старе місто і катакомби. Поки що чернетка.',
     '2027-07-05', '2027-07-12', 25000, 'UAH', FALSE, (SELECT id FROM app_users WHERE username = 'olena')),
    ('Львів і Краків', 'Потягом зі Львова до Кракова, по два дні в кожному місті.',
     '2027-03-20', '2027-03-24', 600, 'EUR', TRUE, (SELECT id FROM app_users WHERE username = 'petro')),
    ('Чернігів за один день', 'Вал, Антонієві печери і П''ятницька церква.',
     '2027-05-09', '2027-05-09', 2500, 'UAH', TRUE, (SELECT id FROM app_users WHERE username = 'petro'));

INSERT INTO locations (travel_plan_id, name, address, latitude, longitude, visit_order, arrival_date, departure_date, budget, notes) VALUES
    ((SELECT id FROM travel_plans WHERE title = 'Карпати на вихідні'), 'Яремче', 'Яремче, Івано-Франківська обл.',
     48.456500, 24.555700, 1, '2027-01-15 10:00+02', '2027-01-16 09:00+02', 3500, 'Водоспад Пробій і сувенірний ринок'),
    ((SELECT id FROM travel_plans WHERE title = 'Карпати на вихідні'), 'Буковель', 'Буковель, Поляниця',
     48.358100, 24.403600, 2, '2027-01-16 11:00+02', '2027-01-18 10:00+02', 7000, 'Підйомник, прокат лиж'),
    ((SELECT id FROM travel_plans WHERE title = 'Карпати на вихідні'), 'Ворохта', 'Ворохта, віадук',
     48.285300, 24.567800, 3, '2027-01-18 12:00+02', '2027-01-18 16:00+02', 800, 'Старий австрійський міст'),
    ((SELECT id FROM travel_plans WHERE title = 'Одеса влітку'), 'Потьомкінські сходи', 'Приморський бульвар, Одеса',
     46.487600, 30.741300, 1, '2027-07-05 15:00+03', '2027-07-05 18:00+03', 0, NULL),
    ((SELECT id FROM travel_plans WHERE title = 'Львів і Краків'), 'Львів, площа Ринок', 'пл. Ринок, Львів',
     49.841900, 24.031500, 1, '2027-03-20 09:00+02', '2027-03-22 07:00+02', 250, 'Кава, ратуша, Личаківський цвинтар'),
    ((SELECT id FROM travel_plans WHERE title = 'Львів і Краків'), 'Краків, Старе місто', 'Rynek Główny, Kraków',
     50.061700, 19.937300, 2, '2027-03-22 13:00+01', '2027-03-24 18:00+01', 300, 'Вавель і Казімеж'),
    ((SELECT id FROM travel_plans WHERE title = 'Чернігів за один день'), 'Вал', 'Чернігів, Дитинець',
     51.484400, 31.307900, 1, '2027-05-09 09:00+03', '2027-05-09 12:00+03', 300, NULL),
    ((SELECT id FROM travel_plans WHERE title = 'Чернігів за один день'), 'Антонієві печери', 'вул. Толстого, Чернігів',
     51.476800, 31.277600, 2, '2027-05-09 12:30+03', '2027-05-09 14:30+03', 200, NULL);
