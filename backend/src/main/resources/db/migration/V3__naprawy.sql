-- V3: zlecenia naprawy zgłaszane przez klientów oraz komentarze serwisu (wiadomości i wyceny)

CREATE TABLE IF NOT EXISTS repairs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    device_category_id INTEGER NOT NULL,
    device_name TEXT NOT NULL,
    problem_description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'NEW'
        CHECK(status IN ('NEW', 'DIAGNOSING', 'AWAITING_APPROVAL', 'IN_REPAIR',
                         'READY_FOR_PICKUP', 'COMPLETED', 'CANCELLED')),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (device_category_id) REFERENCES device_categories(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS repair_comments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    repair_id INTEGER NOT NULL,
    author_id INTEGER,
    kind TEXT NOT NULL CHECK(kind IN ('MESSAGE', 'QUOTE')),
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (repair_id) REFERENCES repairs(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_repairs_user ON repairs(user_id);
CREATE INDEX idx_repairs_status ON repairs(status);
CREATE INDEX idx_repair_comments_repair ON repair_comments(repair_id);
