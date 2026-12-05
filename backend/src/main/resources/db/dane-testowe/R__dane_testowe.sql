-- Dane testowe (uruchamiane przy DANE_TESTOWE=true). Skrypt jest idempotentny.
-- Odpowiada danym, które frontend miał wcześniej wpisane na sztywno.

INSERT INTO device_categories (device_name, description)
SELECT 'Laptop', 'Laptopy i notebooki'
WHERE NOT EXISTS (SELECT 1 FROM device_categories WHERE device_name = 'Laptop');

INSERT INTO device_categories (device_name, description)
SELECT 'Smartfon', 'Telefony komórkowe'
WHERE NOT EXISTS (SELECT 1 FROM device_categories WHERE device_name = 'Smartfon');

INSERT INTO device_categories (device_name, description)
SELECT 'Komputer stacjonarny', 'Komputery PC typu desktop'
WHERE NOT EXISTS (SELECT 1 FROM device_categories WHERE device_name = 'Komputer stacjonarny');

INSERT INTO device_categories (device_name, description)
SELECT 'Nośnik danych', 'Dyski i pamięci zewnętrzne'
WHERE NOT EXISTS (SELECT 1 FROM device_categories WHERE device_name = 'Nośnik danych');

INSERT INTO service_kind (kind_name, description)
SELECT 'Naprawa', 'Naprawa uszkodzonego sprzętu'
WHERE NOT EXISTS (SELECT 1 FROM service_kind WHERE kind_name = 'Naprawa');

INSERT INTO service_kind (kind_name, description)
SELECT 'Wymiana', 'Wymiana podzespołów'
WHERE NOT EXISTS (SELECT 1 FROM service_kind WHERE kind_name = 'Wymiana');

INSERT INTO service_kind (kind_name, description)
SELECT 'Oprogramowanie', 'Systemy, instalacje i usuwanie wirusów'
WHERE NOT EXISTS (SELECT 1 FROM service_kind WHERE kind_name = 'Oprogramowanie');

INSERT INTO service_kind (kind_name, description)
SELECT 'Modernizacja', 'Rozbudowa i zwiększanie wydajności'
WHERE NOT EXISTS (SELECT 1 FROM service_kind WHERE kind_name = 'Modernizacja');

-- wcześniejsze przykładowe usługi zastępuje katalog poniżej
UPDATE services SET is_active = 0 WHERE service_name IN ('Wymiana matrycy', 'Czyszczenie układu chłodzenia', 'Wymiana baterii', 'Pełna diagnostyka PC');

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Naprawa komputerów stacjonarnych', k.id, 'Diagnostyka, naprawa oraz modernizacja laptopów i notebooków większości popularnych marek. Przywracamy sprawność urządzenia szybko i bezpiecznie.', 'od 100 zł', '1–3 dni', '1 rok', '/images/services/img1.png', 1
FROM service_kind k
WHERE k.kind_name = 'Naprawa'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Naprawa laptopów i notebooków', k.id, 'Kompleksowy serwis laptopów.', 'od 100 zł', '1–3 dni', '1 rok', '/images/services/img2.png', 1
FROM service_kind k
WHERE k.kind_name = 'Naprawa'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Naprawa laptopów i notebooków');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Naprawa laptopów i notebooków';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Naprawa laptopów i notebooków';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Naprawa laptopów i notebooków';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Naprawa laptopów i notebooków';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Usuwanie wirusów i malware', k.id, 'Ochrona i oczyszczanie systemu.', 'od 80 zł', '1–2 dni', 'Brak', '/images/services/img3.png', 1
FROM service_kind k
WHERE k.kind_name = 'Oprogramowanie'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Usuwanie wirusów i malware');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Usuwanie wirusów i malware';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Usuwanie wirusów i malware';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Usuwanie wirusów i malware';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Usuwanie wirusów i malware';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Modernizacja sprzętu komputerowego', k.id, 'Zwiększ wydajność swojego komputera.', 'od 120 zł', '1–3 dni', '1 rok', '/images/services/img4.png', 1
FROM service_kind k
WHERE k.kind_name = 'Modernizacja'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Naprawa komputerów PC', k.id, 'Diagnostyka i naprawa komputerów PC.', 'od 100 zł', '1–3 dni', '1 rok', '/images/services/img1.png', 1
FROM service_kind k
WHERE k.kind_name = 'Naprawa'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Naprawa komputerów PC');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Naprawa komputerów PC';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Naprawa komputerów PC';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Naprawa komputerów PC';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Naprawa komputerów PC';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Naprawa laptopów – serwis ekspresowy', k.id, 'Kompleksowy serwis laptopów.', 'od 100 zł', '1–3 dni', '1 rok', '/images/services/img2.png', 1
FROM service_kind k
WHERE k.kind_name = 'Naprawa'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Naprawa laptopów – serwis ekspresowy');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Naprawa laptopów – serwis ekspresowy';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Naprawa laptopów – serwis ekspresowy';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Naprawa laptopów – serwis ekspresowy';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Naprawa laptopów – serwis ekspresowy';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Usuwanie wirusów – zdalnie i w serwisie', k.id, 'Ochrona i oczyszczanie systemu.', 'od 80 zł', '1–2 dni', 'Brak', '/images/services/img3.png', 1
FROM service_kind k
WHERE k.kind_name = 'Oprogramowanie'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Usuwanie wirusów – zdalnie i w serwisie');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Usuwanie wirusów – zdalnie i w serwisie';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Usuwanie wirusów – zdalnie i w serwisie';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Usuwanie wirusów – zdalnie i w serwisie';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Usuwanie wirusów – zdalnie i w serwisie';

INSERT INTO services (service_name, service_kind_id, description, price_label, duration_label,
                      warranty, image_url, is_active)
SELECT 'Modernizacja i wymiana podzespołów', k.id, 'Zwiększ wydajność swojego komputera.', 'od 120 zł', '1–3 dni', '1 rok', '/images/services/img4.png', 1
FROM service_kind k
WHERE k.kind_name = 'Modernizacja'
  AND NOT EXISTS (SELECT 1 FROM services WHERE service_name = 'Modernizacja i wymiana podzespołów');

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 1, 'Diagnoza i identyfikacja usterki' FROM services WHERE service_name = 'Modernizacja i wymiana podzespołów';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 2, 'Wymiana uszkodzonych podzespołów' FROM services WHERE service_name = 'Modernizacja i wymiana podzespołów';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 3, 'Czyszczenie i konserwacja sprzętu' FROM services WHERE service_name = 'Modernizacja i wymiana podzespołów';

INSERT OR IGNORE INTO service_scope_items (service_id, position, label)
SELECT id, 4, 'Modernizacja i rozbudowa komputera' FROM services WHERE service_name = 'Modernizacja i wymiana podzespołów';

-- Konta przykładowe nie mają hasła, więc nie da się na nie zalogować (hash nie jest poprawny).

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('anna.kowalska@example.com', '!', 'Anna', 'Kowalska', '000000001', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('piotr.nowak@example.com', '!', 'Piotr', 'Nowak', '000000002', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('maria.wisniewska@example.com', '!', 'Maria', 'Wiśniewska', '000000003', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('pawel.wojcik@example.com', '!', 'Paweł', 'Wójcik', '000000004', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('julia.kowalczyk@example.com', '!', 'Julia', 'Kowalczyk', '000000005', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('adam.kaminski@example.com', '!', 'Adam', 'Kamiński', '000000006', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('ewa.lewandowska@example.com', '!', 'Ewa', 'Lewandowska', '000000007', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('michal.zielinski@example.com', '!', 'Michał', 'Zieliński', '000000008', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('karolina.szymanska@example.com', '!', 'Karolina', 'Szymańska', '000000009', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('tomasz.wozniak@example.com', '!', 'Tomasz', 'Woźniak', '000000010', 'CLIENT');

INSERT OR IGNORE INTO users (email, password_hash, first_name, last_name, phone_number, role)
VALUES ('jan.kowalski@example.com', '!', 'Jan', 'Kowalski', NULL, 'ADMIN');

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1001, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Dell Inspiron 15', 'Diagnostyka układu zasilania i płyty głównej', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'NEW',
       '2026-11-24 00:00:00', '2026-11-24 00:00:00', NULL
FROM users u WHERE u.email = 'anna.kowalska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1002, u.id, (SELECT id FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego'), NULL, 'Lenovo ThinkPad T480', 'Montaż dysku SSD 1 TB i przeniesienie danych', 'Proszę o potwierdzenie kompatybilności części przed montażem.', 'NEW',
       '2026-11-17 00:00:00', '2026-11-17 00:00:00', NULL
FROM users u WHERE u.email = 'piotr.nowak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1003, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), NULL, 'ASUS TUF Gaming', 'Czyszczenie wentylatorów i wymiana pasty termoprzewodzącej', 'Proszę o dokładne czyszczenie sprzętu i sprawdzenie jego temperatur.', 'NEW',
       '2026-11-10 00:00:00', '2026-11-10 00:00:00', NULL
FROM users u WHERE u.email = 'maria.wisniewska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1004, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'MacBook Air M1', 'Wymiana akumulatora', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-20 00:00:00', '2026-11-20 00:00:00', NULL
FROM users u WHERE u.email = 'pawel.wojcik@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1005, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'HP Pavilion 15', 'Wymiana uszkodzonej matrycy', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-13 00:00:00', '2026-11-13 00:00:00', NULL
FROM users u WHERE u.email = 'julia.kowalczyk@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1006, u.id, (SELECT id FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego'), NULL, 'Lenovo Legion 5', 'Rozbudowa pamięci RAM do 32 GB', 'Proszę o potwierdzenie kompatybilności części przed montażem.', 'NEW',
       '2026-11-23 00:00:00', '2026-11-23 00:00:00', NULL
FROM users u WHERE u.email = 'adam.kaminski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1007, u.id, (SELECT id FROM services WHERE service_name = 'Usuwanie wirusów i malware'), NULL, 'Urządzenie nieokreślone', 'Instalacja Windows 11 i sterowników', 'Proszę o zachowanie istniejących danych, jeśli to możliwe.', 'NEW',
       '2026-11-16 00:00:00', '2026-11-16 00:00:00', NULL
FROM users u WHERE u.email = 'ewa.lewandowska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1008, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'Dell Latitude 5420', 'Wymiana gniazda zasilania', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-09 00:00:00', '2026-11-09 00:00:00', NULL
FROM users u WHERE u.email = 'michal.zielinski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1009, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Komputer stacjonarny Ryzen 5', 'Sprawdzenie zasilacza i stabilności podzespołów', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'NEW',
       '2026-11-19 00:00:00', '2026-11-19 00:00:00', NULL
FROM users u WHERE u.email = 'karolina.szymanska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1010, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), NULL, 'Seagate Expansion 2 TB', 'Próba odzyskania dokumentów', 'Najbardziej zależy mi na odzyskaniu dokumentów i zdjęć.', 'NEW',
       '2026-11-12 00:00:00', '2026-11-12 00:00:00', NULL
FROM users u WHERE u.email = 'tomasz.wozniak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1011, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'Lenovo IdeaPad 3', 'Wymiana klawiatury', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-22 00:00:00', '2026-11-22 00:00:00', NULL
FROM users u WHERE u.email = 'anna.kowalska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1012, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Microsoft Surface Laptop 4', 'Diagnostyka karty sieciowej', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'NEW',
       '2026-11-15 00:00:00', '2026-11-15 00:00:00', NULL
FROM users u WHERE u.email = 'piotr.nowak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1013, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), NULL, 'Urządzenie nieokreślone', 'Usunięcie kurzu z obudowy', 'Proszę o dokładne czyszczenie sprzętu i sprawdzenie jego temperatur.', 'NEW',
       '2026-11-08 00:00:00', '2026-11-08 00:00:00', NULL
FROM users u WHERE u.email = 'maria.wisniewska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1014, u.id, (SELECT id FROM services WHERE service_name = 'Usuwanie wirusów i malware'), NULL, 'Dell OptiPlex 7090', 'Usuwanie złośliwego oprogramowania', 'Proszę o zachowanie istniejących danych, jeśli to możliwe.', 'NEW',
       '2026-11-18 00:00:00', '2026-11-18 00:00:00', NULL
FROM users u WHERE u.email = 'pawel.wojcik@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1015, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'MSI Modern 14', 'Naprawa zawiasów', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-11 00:00:00', '2026-11-11 00:00:00', NULL
FROM users u WHERE u.email = 'julia.kowalczyk@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1016, u.id, (SELECT id FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego'), NULL, 'Komputer stacjonarny Intel i7', 'Montaż karty graficznej', 'Proszę o potwierdzenie kompatybilności części przed montażem.', 'NEW',
       '2026-11-21 00:00:00', '2026-11-21 00:00:00', NULL
FROM users u WHERE u.email = 'adam.kaminski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1017, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Acer Aspire 5', 'Sprawdzenie wydajności dysku i pamięci RAM', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'NEW',
       '2026-11-14 00:00:00', '2026-11-14 00:00:00', NULL
FROM users u WHERE u.email = 'ewa.lewandowska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1018, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'ASUS VivoBook 15', 'Diagnostyka po zalaniu', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'NEW',
       '2026-11-24 00:00:00', '2026-11-24 00:00:00', NULL
FROM users u WHERE u.email = 'michal.zielinski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1019, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Urządzenie nieokreślone', 'Diagnostyka braku obrazu', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'NEW',
       '2026-11-17 00:00:00', '2026-11-17 00:00:00', NULL
FROM users u WHERE u.email = 'karolina.szymanska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1020, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), NULL, 'Acer Nitro 5', 'Kontrola układu chłodzenia', 'Proszę o dokładne czyszczenie sprzętu i sprawdzenie jego temperatur.', 'NEW',
       '2026-11-10 00:00:00', '2026-11-10 00:00:00', NULL
FROM users u WHERE u.email = 'tomasz.wozniak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1021, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'Dell Inspiron 15', 'Diagnostyka układu zasilania i płyty głównej', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'IN_REPAIR',
       '2026-11-20 00:00:00', '2026-11-20 00:00:00', NULL
FROM users u WHERE u.email = 'anna.kowalska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10211, 1021, u.id, 'MESSAGE', 'Wstępna diagnostyka wykazała niestabilne napięcie w układzie zasilania. Trwa sprawdzanie płyty głównej.', '2026-11-20 09:30:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1021);

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1022, u.id, (SELECT id FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'Lenovo ThinkPad T480', 'Montaż dysku SSD 1 TB i przeniesienie danych', 'Proszę o potwierdzenie kompatybilności części przed montażem.', 'IN_REPAIR',
       '2026-11-13 00:00:00', '2026-11-13 00:00:00', NULL
FROM users u WHERE u.email = 'piotr.nowak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10221, 1022, u.id, 'MESSAGE', 'Potwierdzono kompatybilność dysku SSD 1 TB. Rozpoczęto tworzenie kopii danych.', '2026-11-13 09:30:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1022);

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1023, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'ASUS TUF Gaming', 'Czyszczenie wentylatorów i wymiana pasty termoprzewodzącej', 'Proszę o dokładne czyszczenie sprzętu i sprawdzenie jego temperatur.', 'IN_REPAIR',
       '2026-11-23 00:00:00', '2026-11-23 00:00:00', NULL
FROM users u WHERE u.email = 'maria.wisniewska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10231, 1023, u.id, 'MESSAGE', 'Stwierdzono znaczne zabrudzenie wentylatorów. Rozpoczęto czyszczenie układu chłodzenia.', '2026-11-23 09:30:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1023);

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1024, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'MacBook Air M1', 'Wymiana akumulatora', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'IN_REPAIR',
       '2026-11-16 00:00:00', '2026-11-16 00:00:00', NULL
FROM users u WHERE u.email = 'pawel.wojcik@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10241, 1024, u.id, 'MESSAGE', 'Test akumulatora wykazał obniżoną pojemność. Oczekiwanie na potwierdzenie kosztów przez klienta.', '2026-11-16 09:30:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1024);

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1025, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'HP Pavilion 15', 'Wymiana uszkodzonej matrycy', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'IN_REPAIR',
       '2026-11-09 00:00:00', '2026-11-09 00:00:00', NULL
FROM users u WHERE u.email = 'julia.kowalczyk@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1045, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), (SELECT id FROM users WHERE email = 'jan.kowalski@example.com'), 'HP Pavilion 15', 'Wymiana uszkodzonej matrycy', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'COMPLETED',
       '2026-11-08 00:00:00', '2026-11-11 00:00:00', '2026-11-11 00:00:00'
FROM users u WHERE u.email = 'adam.kaminski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10453, 1045, u.id, 'QUOTE', 'Końcowe rozliczenie naprawy:

- Matryca: 1 szt. × 350.00 zł = 350.00 zł
- Wymiana matrycy: 1 szt. × 100.00 zł = 100.00 zł

Całkowity koszt: 450.00 zł', '2026-11-11 13:30:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1045);

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10452, 1045, u.id, 'MESSAGE', 'Wymieniono matrycę. Test obrazu, podświetlenia i działania laptopa zakończony pomyślnie.', '2026-11-11 12:15:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1045);

INSERT OR IGNORE INTO repair_comments (id, repair_id, author_id, kind, content, created_at)
SELECT 10451, 1045, u.id, 'MESSAGE', 'Potwierdzono uszkodzenie matrycy. Klient zaakceptował koszt wymiany w wysokości 450 zł.', '2026-11-08 10:20:00'
FROM users u WHERE u.email = 'jan.kowalski@example.com' AND EXISTS (SELECT 1 FROM repairs WHERE id = 1045);

INSERT OR IGNORE INTO repair_cost_items (id, repair_id, name, quantity, unit_price)
SELECT 10451, 1045, 'Matryca', 1, 350.00 WHERE EXISTS (SELECT 1 FROM repairs WHERE id = 1045);

INSERT OR IGNORE INTO repair_cost_items (id, repair_id, name, quantity, unit_price)
SELECT 10452, 1045, 'Wymiana matrycy', 1, 100.00 WHERE EXISTS (SELECT 1 FROM repairs WHERE id = 1045);

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1046, u.id, (SELECT id FROM services WHERE service_name = 'Modernizacja sprzętu komputerowego'), NULL, 'Lenovo Legion 5', 'Rozbudowa pamięci RAM do 32 GB', 'Proszę o potwierdzenie kompatybilności części przed montażem.', 'CANCELLED',
       '2026-11-15 00:00:00', '2026-11-15 00:00:00', NULL
FROM users u WHERE u.email = 'ewa.lewandowska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1047, u.id, (SELECT id FROM services WHERE service_name = 'Usuwanie wirusów i malware'), NULL, 'Urządzenie nieokreślone', 'Instalacja Windows 11 i sterowników', 'Proszę o zachowanie istniejących danych, jeśli to możliwe.', 'CANCELLED',
       '2026-11-08 00:00:00', '2026-11-08 00:00:00', NULL
FROM users u WHERE u.email = 'michal.zielinski@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1048, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa laptopów i notebooków'), NULL, 'Dell Latitude 5420', 'Wymiana gniazda zasilania', 'Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.', 'CANCELLED',
       '2026-11-18 00:00:00', '2026-11-18 00:00:00', NULL
FROM users u WHERE u.email = 'karolina.szymanska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1049, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów stacjonarnych'), NULL, 'Komputer stacjonarny Ryzen 5', 'Sprawdzenie zasilacza i stabilności podzespołów', 'Proszę o sprawdzenie przyczyny problemu i informację o kosztach naprawy.', 'REJECTED',
       '2026-11-11 00:00:00', '2026-11-11 00:00:00', NULL
FROM users u WHERE u.email = 'tomasz.wozniak@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;

INSERT INTO repairs (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                     status, created_at, updated_at, completed_at)
SELECT 1050, u.id, (SELECT id FROM services WHERE service_name = 'Naprawa komputerów PC'), NULL, 'Seagate Expansion 2 TB', 'Próba odzyskania dokumentów', 'Najbardziej zależy mi na odzyskaniu dokumentów i zdjęć.', 'REJECTED',
       '2026-11-21 00:00:00', '2026-11-21 00:00:00', NULL
FROM users u WHERE u.email = 'anna.kowalska@example.com'
ON CONFLICT(id) DO UPDATE SET service_id = excluded.service_id, technician_id = excluded.technician_id,
    scope = excluded.scope, problem_description = excluded.problem_description, status = excluded.status,
    completed_at = excluded.completed_at;
