-- V7: kategorie usług z formularza panelu technika muszą istnieć także bez danych testowych.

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
