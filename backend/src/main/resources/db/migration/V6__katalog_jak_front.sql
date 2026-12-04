-- V6: usługa ma cenę i czas realizacji jako tekst, tak jak w formularzu panelu technika.
-- Znikają base_cost, estimated_duration_minutes i device_categorie_id.
-- Klucze obce są wyłączone na czas przebudowy, żeby DROP TABLE nie uruchomił kaskad.
-- PRAGMA nie działa wewnątrz transakcji, dlatego Flyway puszcza plik bez niej (patrz .conf).

PRAGMA foreign_keys = OFF;

CREATE TABLE services_new (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    service_name TEXT NOT NULL,
    service_kind_id INTEGER NOT NULL,
    description TEXT NOT NULL,
    price_label TEXT NOT NULL,
    duration_label TEXT NOT NULL,
    warranty TEXT,
    image_url TEXT,
    is_active INTEGER NOT NULL DEFAULT 1 CHECK(is_active IN (0, 1)),
    FOREIGN KEY (service_kind_id) REFERENCES service_kind(id) ON DELETE RESTRICT
);

INSERT INTO services_new (id, service_name, service_kind_id, description, price_label, duration_label,
                          warranty, image_url, is_active)
SELECT id, service_name, service_kind_id, description,
       'od ' || CASE WHEN base_cost = CAST(base_cost AS INTEGER)
                     THEN CAST(CAST(base_cost AS INTEGER) AS TEXT)
                     ELSE CAST(base_cost AS TEXT) END || ' zł',
       COALESCE(duration_label,
                CASE WHEN estimated_duration_minutes % 60 = 0
                     THEN (estimated_duration_minutes / 60) || ' godz.'
                     ELSE estimated_duration_minutes || ' min' END),
       warranty, image_url, COALESCE(is_active, 1)
FROM services;

DROP TABLE services;
ALTER TABLE services_new RENAME TO services;

CREATE INDEX idx_services_service_kind ON services(service_kind_id);

PRAGMA foreign_keys = ON;
