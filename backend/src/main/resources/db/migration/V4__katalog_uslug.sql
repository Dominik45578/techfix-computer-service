-- V4: dane katalogu usług potrzebne stronie: link do obrazka (publiczny adres, nie plik), gwarancja,
-- opis czasu realizacji dla klienta oraz punkty zakresu usługi.

ALTER TABLE services ADD COLUMN image_url TEXT;
ALTER TABLE services ADD COLUMN warranty TEXT;
ALTER TABLE services ADD COLUMN duration_label TEXT;

CREATE TABLE IF NOT EXISTS service_scope_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    service_id INTEGER NOT NULL,
    position INTEGER NOT NULL,
    label TEXT NOT NULL,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    UNIQUE (service_id, position)
);

CREATE INDEX idx_service_scope_service ON service_scope_items(service_id);
