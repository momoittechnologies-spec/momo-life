PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS users (id TEXT PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS drafts (
 id TEXT PRIMARY KEY, owner_id TEXT NOT NULL REFERENCES users(id),
 source TEXT NOT NULL, kind TEXT NOT NULL, title TEXT NOT NULL,
 due_at TEXT, amount_paise INTEGER, status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending','confirmed','rejected')),
 created_at TEXT NOT NULL, record_id TEXT UNIQUE
);
CREATE TABLE IF NOT EXISTS records (
 id TEXT PRIMARY KEY, owner_id TEXT NOT NULL REFERENCES users(id), draft_id TEXT UNIQUE NOT NULL REFERENCES drafts(id),
 kind TEXT NOT NULL CHECK(kind IN ('memory','task','renewal','loan')),
 title TEXT NOT NULL, due_at TEXT, amount_paise INTEGER CHECK(amount_paise IS NULL OR amount_paise>=0),
 status TEXT NOT NULL CHECK(status IN ('active','completed','cancelled','deleted')),
 version INTEGER NOT NULL DEFAULT 1, created_at TEXT NOT NULL, updated_at TEXT NOT NULL,
 CHECK(kind!='memory' OR due_at IS NULL), CHECK(kind!='loan' OR amount_paise IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS records_owner_due ON records(owner_id,status,due_at);
CREATE TABLE IF NOT EXISTS audit (
 id INTEGER PRIMARY KEY AUTOINCREMENT, owner_id TEXT NOT NULL REFERENCES users(id),
 record_id TEXT NOT NULL, action TEXT NOT NULL, at TEXT NOT NULL
);
INSERT OR IGNORE INTO users VALUES ('demo-a','Demo A'),('demo-b','Demo B');
