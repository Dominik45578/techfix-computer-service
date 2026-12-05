-- V8: zgłoszenie wskazuje usługę i zakres z katalogu, a nie kategorię urządzenia.
-- Usługi nie mają już kategorii urządzenia (V6), więc kolumna device_category_id znika.
-- Klucze obce są wyłączone na czas przebudowy, żeby DROP TABLE nie skasował kaskadą
-- komentarzy i pozycji rozliczenia. PRAGMA nie działa w transakcji (patrz .conf).

PRAGMA foreign_keys = OFF;

CREATE TABLE repairs_new (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    service_id INTEGER,
    technician_id INTEGER,
    device_name TEXT NOT NULL,
    scope TEXT,
    problem_description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'NEW'
        CHECK(status IN ('NEW', 'ACCEPTED', 'IN_REPAIR', 'COMPLETED', 'CANCELLED', 'REJECTED')),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE SET NULL,
    FOREIGN KEY (technician_id) REFERENCES users(id) ON DELETE SET NULL,
    CHECK ((status = 'COMPLETED') = (completed_at IS NOT NULL)),
    CHECK (status NOT IN ('ACCEPTED', 'IN_REPAIR', 'COMPLETED') OR technician_id IS NOT NULL)
);

-- Zlecenia w toku bez technika z wcześniejszych wersji wracają do kolejki.
INSERT INTO repairs_new (id, user_id, service_id, technician_id, device_name, scope, problem_description,
                         status, created_at, updated_at, completed_at)
SELECT id, user_id, service_id, technician_id, device_name, scope, problem_description,
       CASE WHEN technician_id IS NULL AND status IN ('ACCEPTED', 'IN_REPAIR') THEN 'NEW'
            WHEN technician_id IS NULL AND status = 'COMPLETED' THEN 'CANCELLED'
            ELSE status END,
       created_at, updated_at,
       CASE WHEN technician_id IS NULL AND status = 'COMPLETED' THEN NULL ELSE completed_at END
FROM repairs;

DROP TABLE repairs;
ALTER TABLE repairs_new RENAME TO repairs;

CREATE INDEX idx_repairs_user ON repairs(user_id);
CREATE INDEX idx_repairs_status ON repairs(status);
CREATE INDEX idx_repairs_technician ON repairs(technician_id);
CREATE INDEX idx_repairs_service ON repairs(service_id);

PRAGMA foreign_keys = ON;
