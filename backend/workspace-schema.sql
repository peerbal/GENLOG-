-- Proposed D1 migration; not yet deployed.
PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS workspaces (
 id TEXT PRIMARY KEY,
 name TEXT NOT NULL,
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS workspace_members (
 workspace_id TEXT NOT NULL REFERENCES workspaces(id),
 auth_subject TEXT NOT NULL,
 role TEXT NOT NULL CHECK(role IN ('owner','admin','technician','viewer')),
 PRIMARY KEY(workspace_id,auth_subject)
);
CREATE TABLE IF NOT EXISTS workspace_records (
 workspace_id TEXT NOT NULL REFERENCES workspaces(id),
 record_id TEXT NOT NULL,
 record_type TEXT NOT NULL CHECK(record_type IN ('job','asset','inspection','estimate','maintenance')),
 payload TEXT NOT NULL CHECK(json_valid(payload)),
 revision INTEGER NOT NULL DEFAULT 1 CHECK(revision > 0),
 deleted INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
 updated_by TEXT NOT NULL,
 updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 PRIMARY KEY(workspace_id,record_id)
);
CREATE TABLE IF NOT EXISTS workspace_changes (
 sequence INTEGER PRIMARY KEY AUTOINCREMENT,
 workspace_id TEXT NOT NULL,
 record_id TEXT NOT NULL,
 revision INTEGER NOT NULL,
 FOREIGN KEY(workspace_id,record_id) REFERENCES workspace_records(workspace_id,record_id)
);
CREATE INDEX IF NOT EXISTS workspace_change_cursor ON workspace_changes(workspace_id,sequence);
CREATE TABLE IF NOT EXISTS workspace_mutations (
 workspace_id TEXT NOT NULL REFERENCES workspaces(id),
 auth_subject TEXT NOT NULL,
 mutation_id TEXT NOT NULL,
 result_json TEXT NOT NULL CHECK(json_valid(result_json)),
 PRIMARY KEY(workspace_id,auth_subject,mutation_id)
);
-- API must verify identity and membership on every operation.
-- Use atomic revision checks and change-log writes, reject stale revisions,
-- enforce role permissions and retain tombstones until clients acknowledge them.
-- Keep private photos in separately authorized object storage.
