-- V10: scheduler usuwa zdarzenie po wysyłce, więc każdy wiersz w events czeka na wysłanie.
-- Kolumna processed_at i indeks oczekujących przestają być potrzebne.
DROP INDEX idx_events_pending;
ALTER TABLE events DROP COLUMN processed_at;
