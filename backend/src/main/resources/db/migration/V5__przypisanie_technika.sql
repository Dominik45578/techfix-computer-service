-- V5: technik przy zleceniu, powiązanie z usługą, data zakończenia, pozycje rozliczenia
-- oraz nowy zestaw statusów (SQLite nie zmienia CHECK przez ALTER, więc tabele są przebudowane).
--
-- Najpierw znika repair_comments, bo DROP TABLE repairs przy włączonych kluczach obcych
-- skasowałby jej wiersze kaskadą. Komentarze wracają z kopii na końcu.

CREATE TABLE repair_comments_backup AS SELECT * FROM repair_comments;
DROP TABLE repair_comments;

CREATE TABLE repairs_new (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    device_category_id INTEGER NOT NULL,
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
    FOREIGN KEY (device_category_id) REFERENCES device_categories(id) ON DELETE RESTRICT,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE SET NULL,
    FOREIGN KEY (technician_id) REFERENCES users(id) ON DELETE SET NULL,
    CHECK ((status = 'COMPLETED') = (completed_at IS NOT NULL))
);

INSERT INTO repairs_new (id, user_id, device_category_id, device_name, problem_description,
                         status, created_at, updated_at, completed_at)
SELECT id, user_id, device_category_id, device_name, problem_description,
       CASE status
           WHEN 'DIAGNOSING' THEN 'ACCEPTED'
           WHEN 'AWAITING_APPROVAL' THEN 'ACCEPTED'
           WHEN 'READY_FOR_PICKUP' THEN 'IN_REPAIR'
           ELSE status
       END,
       created_at, updated_at,
       CASE WHEN status = 'COMPLETED' THEN updated_at END
FROM repairs;

DROP TABLE repairs;
ALTER TABLE repairs_new RENAME TO repairs;

CREATE TABLE repair_comments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    repair_id INTEGER NOT NULL,
    author_id INTEGER,
    kind TEXT NOT NULL CHECK(kind IN ('MESSAGE', 'QUOTE')),
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (repair_id) REFERENCES repairs(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL
);

INSERT INTO repair_comments SELECT * FROM repair_comments_backup;
DROP TABLE repair_comments_backup;

CREATE TABLE repair_cost_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    repair_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    quantity INTEGER NOT NULL CHECK(quantity > 0),
    unit_price REAL NOT NULL CHECK(unit_price >= 0),
    FOREIGN KEY (repair_id) REFERENCES repairs(id) ON DELETE CASCADE
);

CREATE INDEX idx_repairs_user ON repairs(user_id);
CREATE INDEX idx_repairs_status ON repairs(status);
CREATE INDEX idx_repairs_technician ON repairs(technician_id);
CREATE INDEX idx_repair_comments_repair ON repair_comments(repair_id);
CREATE INDEX idx_repair_cost_items_repair ON repair_cost_items(repair_id);
