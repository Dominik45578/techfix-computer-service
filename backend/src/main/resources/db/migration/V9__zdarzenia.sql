-- V9: zdarzenia aplikacji dla powiadomień e-mail.
-- user_id: użytkownik, do którego idzie powiadomienie (zawsze obecny).
-- reference_id: rekord, którego dotyczy zdarzenie, np. id zgłoszenia; znaczenie zależy od typu.
-- processed_at = NULL oznacza zdarzenie czekające na wysyłkę; wysyłka jest jednorazowa, bez ponowień.

CREATE TABLE events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type TEXT NOT NULL,
    user_id INTEGER NOT NULL,
    reference_id INTEGER,
    created_at DATETIME NOT NULL,
    processed_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_events_pending ON events(id) WHERE processed_at IS NULL;
